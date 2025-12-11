// ini class untuk nge handle semuanya yang ditunjukkan ke layar.

package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import entity.chef.Chef;
import entity.chef.ChefUI;
import object.items.ingredients.Ingredient;
import object.items.kitchen_utensils.KitchenUtensil;
import object.stations.OBJ_CookingStation;
import object.stations.Station;
import world.TileManager;

public class GamePanel extends JPanel implements Runnable{
    
    // SCREEN SETTINGS
    final int originalTileSize = 20; // 16x16 tile
    final int scale = 3;

    public final int tileSize = originalTileSize * scale; // 48x48 tile
    public final int maxScreenCol = 14 + 6;
    public final int maxScreenRow = 10 + 3;
    public final int screenWidth = tileSize * maxScreenCol; // 768 pixels
    public final int screenHeight = tileSize * maxScreenRow; // 576 pixels

    // FPS
    int FPS = 60;

    // GAME STATE
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int gameOverState = 3;

    // SYSTEM
    public TileManager tileM = new TileManager(this);
    public InputHandler inputH = new InputHandler(this);
    public Sound music = new Sound();
    public Sound se = new Sound();
    public CollisionChecker cChecker = new CollisionChecker(this);
    public AssetManager aSetter = new AssetManager(this);
    public UI ui = new UI(this);
    
    // ORDER MANAGER (Threaded)
    public OrderManager orderManager = new OrderManager(this);

    // GAME STATE & SCORE
    public int score = 0;
    public int gameTime = 180; // Contoh: 180 detik (3 menit)
    private int timerCounter = 0; // Helper untuk menghitung detik
    public boolean gameFinished = false;

    Thread gameThread;

    // ENTITY AND OBJECT

    // ENTITY MANAGEMENT
    // Kita buat array untuk ChefUI agar mudah dicek collisionnya
    public ChefUI[] chefUIs = new ChefUI[2];
    
    // Logic Chefs
    public Chef chef1;
    public Chef chef2;

    // Pointer ke Chef yang sedang aktif
    public int activeChefIndex = 0; 
    public ChefUI chefUI; // Pointer aktif untuk kompatibilitas
    public Chef chef;     // Pointer aktif untuk kompatibilitas

    // jumlahnya udh fix ada 39 stations di burger map
    // 5 Ingredient Storage
    // 1 Plate Storage (In the start only contains 4 plate and throughout the whole game only have 4 plate too 🥀)
    // 4 Cooking Station (4 Frying pan on top on the start too)
    // 3 Cutting Station
    // 2 Washing Station (digabung jadi 1 btw)
    // 2 Serving Counter (digabung jadi 1 juga seinget gw)
    // 1 Trash Station
    // 21 Assembly Station
    public Station stations[] = new Station[39]; 

    // Jumlahnya udah tetap ada 8 kitchen utensils
    // 4 Plate
    // 4 Frying Pan
    public List<KitchenUtensil> utensils = new ArrayList<>();

    // ingredient yang sedang aktif di dunia/map (di lantai, di station, atau di tangan chef)
    // Tidak termasuk yang masih "disimpan" di IngredientStorage (karena itu infinite)
    public List<Ingredient> activeIngredients = new ArrayList<>();

    public GamePanel() {

        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(inputH);
        this.setFocusable(true);

        // INISIALISASI 2 CHEF
        chef1 = new Chef(this, 1, "Chef A");
        chef2 = new Chef(this, 2, "Chef B");

        // INISIALISASI 2 UI
        chefUIs[0] = new ChefUI(this, inputH, chef1, tileSize * 6, tileSize * 2);
        chefUIs[1] = new ChefUI(this, inputH, chef2, tileSize * 8, tileSize * 5);

        // Set Posisi Awal Beda
        // chefUIs[0].x = tileSize * 6; 
        // chefUIs[0].y = tileSize * 2;
        // chefUIs[1].x = tileSize * 8; 
        // chefUIs[1].y = tileSize * 5;

        // Set Active Awal
        chefUIs[0].isActive = true;
        chefUIs[1].isActive = false;
        
        // Agar UI.java bisa akses chef aktif untuk gambar di Title Screen
        // Kita buat variable helper atau akses via array
        this.chefUI = chefUIs[0]; // Default pointer (untuk kompatibilitas kode lama)
        this.chef = chef1;

    }

    public void setupGame() {

        this.aSetter.setObject();

        // ini i nya sesuai dengan index yang menunjuk ke element theme songnya
        playMusic(0);
        this.gameState = this.titleState;

        // Start Order Thread saat game benar-benar mulai (bisa dipindah ke input handler saat enter new game)
        // Tapi untuk aman, start di sini, nanti di run() orderManager cek gameState
        orderManager.start(); 

    }

    public void resetGame() {
        // 1. Reset Data Game
        score = 0;
        gameTime = 180;
        timerCounter = 0;
        
        // 2. Reset Order
        orderManager.reset();

        // 3. Reset Object & Items
        activeIngredients.clear(); // Hapus bahan di lantai
        utensils.clear();          // Hapus panci/piring lama
        // Panggil AssetManager lagi untuk spawn ulang Station & Utensil di posisi awal
        aSetter.setObject();       

        // 4. Reset Chef 1
        chefUIs[0].x = tileSize * 6; 
        chefUIs[0].y = tileSize * 2;
        chefUIs[0].direction = "down";
        chef1.setHeldItem(null);
        chef1.isBusy = false;

        // 5. Reset Chef 2
        chefUIs[1].x = tileSize * 8; 
        chefUIs[1].y = tileSize * 5;
        chefUIs[1].direction = "down";
        chef2.setHeldItem(null);
        chef2.isBusy = false;

        // 6. Reset Active Chef
        activeChefIndex = 0;
        chefUIs[0].isActive = true;
        chefUIs[1].isActive = false;
        
        // Update pointer
        this.chefUI = chefUIs[0];
        this.chef = chef1;

        // 7. Restart Music Title
        stopMusic();
        playMusic(0); // Mainkan lagu Title Screen
    }

    public void startGameThread() {
        this.gameThread = new Thread(this);
        this.gameThread.setName("Game-Main-Thread");
        this.gameThread.start();
    }

    @Override
    // oh ya main game loopnya untuk saat ini menggunakan teknik delta time, lumayan bagus teknik nya untuk ngebuat renderingnya ringan. Masih bisa diubah
    public void run(){

        double drawInterval = 1000000000/FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timer = 0;
        int drawCount = 0; // ini attribut cuman untuk nunjukkin frame yang digambar ke layar per secondnya (FPS)

        while (this.gameThread.isAlive()) {

            currentTime = System.nanoTime();

            delta += (currentTime - lastTime) / drawInterval;
            timer += (currentTime - lastTime);
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
                drawCount++;
            }

            if (timer >= 1000000000) {
                System.out.println("FPS: " + drawCount);
                drawCount = 0;
                timer = 0;
            }
        }
    }

    // method yang kalo dipanggil akan update si chef, baik itu animasinya, interaksinya, dll
    // dipake di method run() yang dijalanin thread nya tiap delta time.
    public void update(){
        
        if (gameState == playState) {
            // 1. SWITCH CHEF LOGIC
            if (inputH.bPressed) {
                switchChef();
                inputH.bPressed = false; // Reset agar tidak switch berulang kali dalam 1 tekan
            }
            
            // 2. UPDATE KEDUA CHEF
            // Walaupun tidak aktif, method update tetap dipanggil 
            // (untuk handle animasi busy atau logic lain, tapi input diblokir di dalam ChefUI)
            chefUIs[0].update();
            chefUIs[1].update();

            // Update pointer kompatibilitas (opsional)
            this.chefUI = chefUIs[activeChefIndex];
            this.chef = (activeChefIndex == 0) ? chef1 : chef2;
            
            // 3. Update Stations (Timer masak, cuci, dll)
            for (Station s : stations) {
                if (s != null) { s.update(); }
            }

            // 4. Update Items (KitchenUtensils) (Jika ada logic update mandiri)
            for (KitchenUtensil k : utensils) {
                if (k != null) { k.update(); }
            }

            // 5. Update Ingredients (Jika ada logic busuk/despawn)
            // Gunakan loop terbalik jika ada kemungkinan remove item saat update
            for (int i = activeIngredients.size() - 1; i >= 0; i--) {
                activeIngredients.get(i).update();
            }
            
            // 4. Cek Game Over (Timer Habis)
            // Asumsi kamu punya logic timer di UI atau GamePanel
            // LOGIC TIMER MUNDUR
            timerCounter++;
            if (timerCounter >= FPS) { // Setiap 60 frame = 1 detik
                gameTime--;
                timerCounter = 0;
                
                // Cek Game Over
                if (gameTime <= 0) {
                    gameState = gameOverState;
                    stopMusic();// Stop lagu gameplay
                    // playSE(game_over_sound); 
                    orderManager.stop(); // Matikan thread order
                }
            }
        }
        else if (gameState == pauseState) {
            // Tidak ada update logic (Game berhenti total)
        }
        else if (gameState == titleState) {
            // Logic menu awal (jika ada animasi background menu)
        }
    }

    public void switchChef() {
        // Matikan chef sekarang
        chefUIs[activeChefIndex].isActive = false;

        // Ganti Index (0 -> 1, 1 -> 0)
        activeChefIndex = (activeChefIndex == 0) ? 1 : 0;

        // Nyalakan chef baru
        chefUIs[activeChefIndex].isActive = true;
        
        System.out.println("Switched to " + ((activeChefIndex == 0) ? chef1.name : chef2.name));
    }

    public void paintComponent(Graphics g){
        
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // TITLE SCREEN
        if (gameState == titleState) {
            ui.draw(g2); 
        }
        // PLAY STATE & PAUSE STATE & GAME OVER
        else {
            // 1. TILE (Lantai)
            this.tileM.draw(g2);

            // 2. STATIONS (Meja & Item di atasnya)
            // Station.draw() otomatis menggambar itemOnTop juga
            for (Station s : stations) {
                if (s != null) {
                    s.draw(g2, this);
                }
            }

            // 3. ITEMS DI LANTAI (Utensils & Ingredients)
            // Kita gambar item ini HANYA jika tidak sedang dipegang Chef & tidak di atas Station
            // (Logic visual ini opsional, tapi aman untuk digambar semua, nanti tertimpa Chef)
            for (KitchenUtensil k : utensils) {
                // Hanya gambar jika item ini TIDAK sedang dipegang chef DAN TIDAK ada di atas station manapun
                // (Logic ini agak berat kalau dicek tiap frame, tapi aman untuk prototype)
                boolean isHeld = (chef1.heldItem == k || chef2.heldItem == k); // Cek kedua chef
                boolean isOnStation = false;
                for(Station s : stations) {
                    if(s != null && s.itemOnTop == k) {
                        isOnStation = true; 
                        break;
                    }
                }
                
                if (k != null && !isHeld && !isOnStation) {
                    k.draw(g2, this);
                }
            }

            for (Ingredient i : activeIngredients) {
                if (i != null) i.draw(g2, this);
            }

            // 4. CHEF (Gambar Keduanya (Pemain & Item yang dipegang))
            chefUIs[0].draw(g2);
            chefUIs[1].draw(g2);
            
            for (Station s : stations) {
                if (s instanceof OBJ_CookingStation) {
                    // Panggil langsung method public yang sudah kita siapkan
                    ((OBJ_CookingStation) s).drawCookingUI(g2, this);
                }
            }
        
            // 5. UI (Score, Timer, Orders, Overlay)
            ui.draw(g2);
        }

        g2.dispose();
    }

    // method to play theme music
    private void playMusic(int i) {
        
        this.music.setFile(i);
        this.music.play();
        this.music.loop();

    }

    // method to stop the music
    public void stopMusic() {
        
        this.music.stop();
    }

    // method to play sound effect
    public void playSE(int i) { // SE = sound effect

        this.se.setFile(i);
        this.se.play();
    }

}

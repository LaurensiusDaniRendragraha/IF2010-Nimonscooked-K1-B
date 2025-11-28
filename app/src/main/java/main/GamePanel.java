// ini class untuk nge handle semuanya yang ditunjukkan ke layar.

package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import entity.chef.Chef;
import object.GameObject;
import order.OrderManager;
import world.TileManager;

public class GamePanel extends JPanel implements Runnable{
    
    // SCREEN SETTINGS
    final int originalTileSize = 16; // 16x16 tile
    final int scale = 3;

    public final int tileSize = originalTileSize * scale; // 48x48 tile
    public final int maxScreenCol = 19;
    public final int maxScreenRow = 10;
    public final int screenWidth = tileSize * maxScreenCol; // 768 pixels
    public final int screenHeight = tileSize * maxScreenRow; // 576 pixels

    // FPS
    int FPS = 60;

    // SYSTEM
    TileManager tileM = new TileManager(this);
    InputHandler inputH = new InputHandler();
    // Sound music = new Sound();
    // Sound se = new Sound();
    public AssetManager aSetter = new AssetManager(this);
    public CollisionChecker cChecker = new CollisionChecker(this);
    public OrderManager orderManager = new OrderManager(this);

    // GAME STATE & SCORE
    public int score = 0;
    public int gameTime = 180; // Contoh: 180 detik (3 menit)
    private int timerCounter = 0; // Helper untuk menghitung detik
    public boolean gameFinished = false;

    Thread gameThread;

    // ENTITY AND OBJECT
    public Chef chef = new Chef(this, inputH);
    public GameObject obj[] = new GameObject[34];

    public GamePanel() {

        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(inputH);
        this.setFocusable(true);

    }

    public void setupGame() {

        this.aSetter.setObject();

        // ini i nya sesuai dengan index yang menunjuk ke element theme songnya
        // playMusic(0);

    }

    public void startGameThread() {
        this.gameThread = new Thread(this);
        this.gameThread.setName("Game-Main-Thread");
        this.gameThread.start();
    }

    @Override
    // public void run() {

    //     double drawInterval = 1000000000/FPS; // 0.01666 seconds
    //     double nextDrawTime = System.nanoTime() + drawInterval;

    //     while (gameThread.isAlive()) {

    //         // 1 UPDATE: update information such as character positions
    //         update();

    //         // 2 DRAW: draw the screen with the updated information
    //         repaint();
            
    //         try {
    //             double remainingTime = nextDrawTime - System.nanoTime();
    //             remainingTime = remainingTime/1000000; // to convert it to millisecond because sleep method only accept millisecond

    //             if (remainingTime < 0) {
    //                 remainingTime = 0;
    //             }

    //             Thread.sleep((long) remainingTime);

    //             nextDrawTime += drawInterval;

    //         } catch (InterruptedException e) {
    //             // TODO Auto-generated catch block
    //             e.printStackTrace();
    //         }
    //     }
        
    // }





    // OVERALL GAME LOOP FOR NOW (*note: Not finished)
    // *note : also, Order Loop and Kitchen Loop should be seperated
    // cth:
    /*
    import java.util.concurrent.Executors;
    import java.util.concurrent.ScheduledExecutorService;
    import java.util.concurrent.TimeUnit;

    public class GameLogicManager {

        private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

        public void start() {
            scheduler.scheduleAtFixedRate(this::orderLoop, 0, 5, TimeUnit.SECONDS);
            scheduler.scheduleAtFixedRate(this::kitchenLoop, 0, 1, TimeUnit.SECONDS);
        }

        private void orderLoop() {
            // Logika new order masuk, cek expired
        }

        private void kitchenLoop() {
            // Simulasi piring kembali setelah 10 detik, proses masak otomatis
        }
    }

    // nanti mungkin pas di integrasi ke game panel kek gini:
    
    public class GamePanel extends JPanel implements Runnable {

        private GameLogicManager logicManager;

        public void setupGame() {
            aSetter.setObject();
            logicManager = new GameLogicManager();
            logicManager.start(); // <─ jalankan loop tambahan
        }
    }

    */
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
        
        this.chef.update();
        this.orderManager.update();
    }

    public void paintComponent(Graphics g){
        
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // TILE
        this.tileM.draw(g2);

        // OBJECT
        for (int i = 0; i < this.obj.length; i++){
            if (obj[i] != null){
                obj[i].draw(g2, this);
            }
        }

        // CHEF
        this.chef.draw(g2);

        g2.dispose();
    }

    // // method to play theme music
    // public void playMusic(int i) {
        
    //     this.music.setFIle(i);
    //     this.music.play();
    //     this.music.loop();

    // }

    // // method to stop the music
    // public void stopMusic() {
        
    //     this.music.stop();
    // }

    // // method to play sound effect
    // public void playSE(int i) { // SE = sound effect

    //     this.se.setFile(i);
    //     this.se.play();
    // }

}

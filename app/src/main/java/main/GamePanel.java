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
import object.stations.OBJ_CuttingStation;
import object.stations.OBJ_ServingCounter;
import object.stations.OBJ_WashingStation;
import object.stations.Station;
import world.TileManager;

public class GamePanel extends JPanel implements Runnable{
    
    // SCREEN SETTINGS
    final int originalTileSize = 20; 
    final int scale = 3;

    public final int tileSize = originalTileSize * scale; // 48x48 tile
    public final int maxScreenCol = 14 + 6;
    public final int maxScreenRow = 10 + 3;
    public final int screenWidth = tileSize * maxScreenCol; 
    public final int screenHeight = tileSize * maxScreenRow; 

    // FPS
    int FPS = 60;

    // GAME STATE
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int resultState = 3;
    public final int howToPlayState = 4;
    public final int stageSelectState = 5; 

    // DIFFICULTY SETTINGS
    public int currentDifficulty = 0; // 0: Easy, 1: Medium, 2: Hard

    // NOTIFICATION SYSTEM
    public String notificationMessage = "";
    public int notificationCounter = 0;
    public Color notificationColor = Color.WHITE;
    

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

    // GAME LOGIC & STATISTICS
    public int score = 0;
    public int targetScore = 300; // Target untuk PASS stage ini
    public int gameTime = 180; // 3 Menit
    private int timerCounter = 0; 
    
    // Statistik Stage
    public int successfulOrders = 0;
    public int failedOrders = 0;
    public int consecutiveFailedOrders = 0; // Untuk trigger Game Over instant
    public final int maxConsecutiveFailures = 3; // Batas gagal berturut-turut
    
    // Result Status
    public boolean isStagePassed = false;
    public String failReason = ""; // "Time's Up" atau "Too Many Failed Orders"
    public int resultScreenTimer = 0;

    Thread gameThread;

    // ENTITY AND OBJECT
    public ChefUI[] chefUIs = new ChefUI[2];
    public Chef chef1;
    public Chef chef2;
    public int activeChefIndex = 0; 
    public ChefUI chefUI; 
    public Chef chef;     

    public Station stations[] = new Station[39]; 
    public List<KitchenUtensil> utensils = new ArrayList<>();
    public List<Ingredient> activeIngredients = new ArrayList<>();

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(inputH);
        this.setFocusable(true);

        chef1 = new Chef(this, 1, "Chef A");
        chef2 = new Chef(this, 2, "Chef B");

        chefUIs[0] = new ChefUI(this, inputH, chef1, tileSize * 6, tileSize * 2);
        chefUIs[1] = new ChefUI(this, inputH, chef2, tileSize * 8, tileSize * 5);

        chefUIs[0].isActive = true;
        chefUIs[1].isActive = false;
        
        this.chefUI = chefUIs[0]; 
        this.chef = chef1;
    }

    public void setupGame() {
        this.aSetter.setObject();
        playMusic(8); // Title Sound
        this.gameState = this.titleState;
    }

    public void resetGame() {
        // 1. STOP SEMUA THREAD STATION
        for (Station s : stations) {
            if (s instanceof OBJ_CuttingStation) ((OBJ_CuttingStation) s).stopAction();
            else if (s instanceof OBJ_CookingStation) ((OBJ_CookingStation) s).stopCookingThread();
            else if (s instanceof OBJ_WashingStation) ((OBJ_WashingStation) s).stopAction();
            else if (s instanceof OBJ_ServingCounter) ((OBJ_ServingCounter) s).reset();
        }
        
        // 2. Reset Data Game
        score = 0;
        gameTime = 180;
        timerCounter = 0;
        successfulOrders = 0;
        failedOrders = 0;
        consecutiveFailedOrders = 0;
        isStagePassed = false;
        failReason = "";
        
        // RESET NOTIFIKASI
        notificationMessage = "";
        notificationCounter = 0;
        
        orderManager.stop(); 
        orderManager.reset();

        // 3. Reset Object & Items
        activeIngredients.clear(); 
        utensils.clear();          
        aSetter.setObject();       

        // 4. Reset Chef
        chefUIs[0].x = tileSize * 6; 
        chefUIs[0].y = tileSize * 2;
        chefUIs[0].direction = "down";
        chef1.setHeldItem(null);
        chef1.isBusy = false;

        chefUIs[1].x = tileSize * 8; 
        chefUIs[1].y = tileSize * 5;
        chefUIs[1].direction = "down";
        chef2.setHeldItem(null);
        chef2.isBusy = false;

        activeChefIndex = 0;
        chefUIs[0].isActive = true;
        chefUIs[1].isActive = false;
        
        this.chefUI = chefUIs[0];
        this.chef = chef1;

        stopMusic();
    }

    public void startGameThread() {
        this.gameThread = new Thread(this);
        this.gameThread.setName("Game-Main-Thread");
        this.gameThread.start();
    }

    @Override
    public void run(){
        double drawInterval = 1000000000/FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (this.gameThread.isAlive()) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }
        }
    }

    public void showNotification(String message, Color color) {
        this.notificationMessage = message;
        this.notificationColor = color;
        this.notificationCounter = 180; // Tampil selama 3 detik (60 FPS * 3)
    }

    public void update(){
        
        if (gameState == playState) {
            // 1. CHECK INSTANT FAIL CONDITION
            if (consecutiveFailedOrders >= maxConsecutiveFailures) {
                finishStage(false, "Too Many Failed Orders!");
                return;
            }

            if (score >= targetScore) {
                finishStage(true, "Target Reached!");
                return;
            }
            
            // 2. SWITCH CHEF LOGIC
            if (inputH.bPressed) {
                switchChef();
                inputH.bPressed = false; 
            }
            
            // 3. UPDATE ENTITIES
            chefUIs[0].update();
            chefUIs[1].update();
            this.chefUI = chefUIs[activeChefIndex];
            this.chef = (activeChefIndex == 0) ? chef1 : chef2;
            
            for (Station s : stations) {
                if (s != null) { s.update(); }
            }
            for (KitchenUtensil k : utensils) {
                if (k != null) { k.update(); }
            }
            for (int i = activeIngredients.size() - 1; i >= 0; i--) {
                activeIngredients.get(i).update();
            }
            
            // 4. TIMER LOGIC
            timerCounter++;
            if (timerCounter >= FPS) { 
                gameTime--;
                timerCounter = 0;
                
                // Cek Time's Up
                if (gameTime <= 0) {
                    // Evaluasi Pass/Fail berdasarkan Target Score
                    if (score >= targetScore) {
                        finishStage(true, "Stage Cleared!");
                    } else {
                        finishStage(false, "Time's Up! Target Not Met.");
                    }
                }
            }
            // UPDATE NOTIFICATION
            if (notificationCounter > 0) {
                notificationCounter--;
            }
        }
    }

    // Method helper untuk mengakhiri stage
    private void finishStage(boolean passed, String reason) {
        this.gameState = resultState;
        this.isStagePassed = passed;
        this.failReason = reason;
        this.resultScreenTimer = 0;
        
        stopMusic();
        orderManager.stop(); 
        
        // Play SFX
        playSE(7); // General Game Over / Result Sound
    }

    public void switchChef() {
        chefUIs[activeChefIndex].isActive = false;
        activeChefIndex = (activeChefIndex == 0) ? 1 : 0;
        chefUIs[activeChefIndex].isActive = true;
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if (gameState == titleState || gameState == howToPlayState || gameState == stageSelectState) {
            ui.draw(g2); 
        }
        else {
            // Draw World
            this.tileM.draw(g2);
            for (Station s : stations) { if (s != null) s.draw(g2, this); }
            
            // Draw Items
            for (KitchenUtensil k : utensils) {
                boolean isHeld = (chef1.heldItem == k || chef2.heldItem == k);
                boolean isOnStation = false;
                for(Station s : stations) { if(s != null && s.itemOnTop == k) { isOnStation = true; break; } }
                if (k != null && !isHeld && !isOnStation) k.draw(g2, this);
            }
            for (Ingredient i : activeIngredients) { if (i != null) i.draw(g2, this); }

            // Draw Chefs
            chefUIs[0].draw(g2);
            chefUIs[1].draw(g2);
            
            for (Station s : stations) {
                if (s instanceof OBJ_CookingStation) ((OBJ_CookingStation) s).drawCookingUI(g2, this);
            }
        
            // Draw UI Overlay
            ui.draw(g2);
        }
        g2.dispose();
    }

    public void playMusic(int i) {
        stopMusic(); // Stop previous music before playing new one
        this.music.setFile(i);
        this.music.setVolume(-15.0f); // Turunkan volume musik background
        this.music.play();
        this.music.loop();
    }
    public void stopMusic() { this.music.stop(); }
    public void playSE(int i) { this.se.setFile(i); this.se.play(); }
}
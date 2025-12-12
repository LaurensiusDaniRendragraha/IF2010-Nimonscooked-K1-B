package object.stations;

import java.awt.Color;
import java.awt.Graphics2D;
import java.io.IOException;

import javax.imageio.ImageIO;

import entity.chef.Chef;
import main.GamePanel;
import main.Logger; // Pakai logger baru
import main.Sound;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;

public class OBJ_CuttingStation extends Station {
    
    // Progress (0 - 100) untuk UI
    // Volatile agar aman dibaca Main Thread saat ditulis Worker Thread
    private volatile int progress = 0; 
    private final int TOTAL_TIME_MS = 3000; // 3 Detik
    
    public volatile boolean isCutting = false;
    private Chef currentChef; 
    private Thread cuttingThread; // Simpan referensi thread
    private Sound choppingSound = new Sound();

    public OBJ_CuttingStation() {
        super("Cutting Station");
        try {
             super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/cuttingStation/cutting_station.png"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    // Method Trigger (Dipanggil sekali oleh CuttingAction)
    public void startAction(Chef chef, GamePanel gp) {
        // Validasi dasar
        if (isCutting || !(itemOnTop instanceof Ingredient)) return;

        this.currentChef = chef;
        this.isCutting = true;
        this.currentChef.isBusy = true; // Kunci Chef di Main Thread
        
        // --- LOGIC RESUME ---
        // Hitung waktu yang sudah dihabiskan berdasarkan progress saat ini
        // Contoh: Progress 50% -> timeAlreadySpent = 1500ms
        final long timeAlreadySpent = (long) ((progress / 100.0) * TOTAL_TIME_MS);

        // START SOUND
        choppingSound.setFile(3);
        choppingSound.play();
        choppingSound.loop();

        // --- CONCURRENCY: START THREAD ---
        Runnable cuttingTask = () -> {
            Logger.log("Started/Resumed cutting " + itemOnTop.name);
            
            // Mundurkan startTime seolah-olah kita sudah bekerja selama timeAlreadySpent
            long startTime = System.currentTimeMillis() - timeAlreadySpent;

            while (progress < 100) {
                // 1. CEK INTERUPSI (Pemain gerak / Chef tidak busy lagi)
                if (!currentChef.isBusy) {
                    Logger.log("Cutting PAUSED by player movement.");
                    isCutting = false;
                    choppingSound.stop(); // STOP SOUND
                    return; // Matikan thread
                }

                try {
                    // Sleep sebentar untuk simulasi proses & update UI smooth
                    Thread.sleep(50); 
                    
                    // Hitung progress berdasarkan waktu berjalan
                    long elapsed = System.currentTimeMillis() - startTime;
                    progress = (int) ((elapsed / (double) TOTAL_TIME_MS) * 100);
                    
                    // Cap di 100 biar ga bablas
                    if (progress > 100) progress = 100;

                } catch (InterruptedException e) {
                    Logger.log("Cutting thread interrupted exception.");
                    return;
                }
            }

            // 2. SELESAI
            completeCutting();
        };

        cuttingThread = new Thread(cuttingTask, "Cutting-Thread-" + chef.id);
        cuttingThread.start();
    }

    public void stopAction() {
        isCutting = false;
        progress = 0;
        choppingSound.stop(); // STOP SOUND
        if (currentChef != null) {
            currentChef.isBusy = false;
            currentChef = null;
        }
        // Thread akan mati sendiri karena loop while(progress < 100) mengecek isCutting
    }

    // Synchronized untuk mencegah race condition saat mengubah state item
    private synchronized void completeCutting() {
        if (itemOnTop instanceof Ingredient) {
            ((Ingredient) itemOnTop).setIngredientState(IngredientState.CHOPPED);
            Logger.log("Cutting Finished!");
        }
        
        isCutting = false;
        progress = 0;
        choppingSound.stop(); // STOP SOUND
        
        // Bebaskan Chef
        if (currentChef != null) {
            currentChef.isBusy = false; // Main Thread akan baca ini di frame berikutnya
            currentChef = null;
        }
    }

    public boolean isProcessing() {
        return progress > 0; // Digunakan untuk Lock Mechanism (Pick Up Block)
    }

    @Override
    public void update() {
        // Update logic kosong karena semua dihandle Thread.
        // Kecuali animasi visual pisau yang butuh sinkronisasi frame rate game
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp){
        super.draw(g2, gp); 

        // GAMBAR PROGRESS BAR
        // Tampilkan bar jika ada progress (walaupun sedang PAUSE/tidak cutting)
        if (progress > 0 && itemOnTop instanceof Ingredient) {
            int barWidth = (int) ((progress / 100.0) * gp.tileSize);
            int barX = screenX;
            int barY = screenY + gp.tileSize + 5; 

            g2.setColor(Color.BLACK);
            g2.fillRect(barX, barY, gp.tileSize, 6);
            
            g2.setColor(Color.GREEN);
            g2.fillRect(barX, barY, barWidth, 6);
        }
            
        // GAMBAR PISAU (Hanya jika sedang AKTIF memotong)
        if (isCutting) {
            drawKnifeAnimation(g2, gp);
        }
    }

    private void drawKnifeAnimation(Graphics2D g2, GamePanel gp) {
        // Gunakan progress atau System.currentTimeMillis untuk animasi
        long time = System.currentTimeMillis();
        int xOffset = (time % 200 < 100) ? -6 : 0; 
        int yOffset = (time % 200 < 100) ? 2 : 0; 

        int centerX = screenX + (gp.tileSize / 2);
        int centerY = screenY + (gp.tileSize / 2) - 15; 
        int knifeX = centerX + xOffset;
        int knifeY = centerY + yOffset;

        g2.setColor(new Color(139, 69, 19)); 
        g2.fillRect(knifeX + 10, knifeY - 2, 12, 8); 

        g2.setColor(new Color(192, 192, 192)); 
        g2.fillRect(knifeX - 15, knifeY, 25, 6); 
        
        if (xOffset < 0) { 
            g2.setColor(new Color(255, 255, 255, 200)); 
            g2.setStroke(new java.awt.BasicStroke(2)); 
            g2.drawLine(screenX + 10, screenY + 25, screenX + 38, screenY + 25);
            g2.setStroke(new java.awt.BasicStroke(1)); 
        }
    }
}
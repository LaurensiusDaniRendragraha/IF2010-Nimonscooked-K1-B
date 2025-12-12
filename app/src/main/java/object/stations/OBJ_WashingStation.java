package object.stations;

import java.awt.Color;
import java.awt.Graphics2D;
import java.io.IOException;
import java.util.Stack;

import javax.imageio.ImageIO;

import entity.chef.Chef;
import main.GamePanel;
import main.Logger;
import main.Sound;
import object.items.kitchen_utensils.OBJ_Plate;

public class OBJ_WashingStation extends Station {
    
    public Stack<OBJ_Plate> dirtyPlates = new Stack<>();
    public OBJ_WashingStation_Output outputStation; 
    
    private volatile int progress = 0;
    private final int TIME_PER_PLATE_MS = 3000;
    
    public volatile boolean isWashing = false;
    private Chef currentChef;
    private Thread washingThread;
    private Sound washingSound = new Sound();

    public OBJ_WashingStation() {
        super("Washing Station");
        try {
            super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/washingStation/washing_station_dirty.png"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void setOutputStation(OBJ_WashingStation_Output output) {
        this.outputStation = output;
    }

    public void addDirtyPlate(OBJ_Plate plate) {
        if (dirtyPlates.contains(plate)) {
            System.out.println("Glitch Prevented: Duplicate dirty plate rejected.");
            return;
        }
        
        if (!plate.isClean()) dirtyPlates.push(plate);
    }

    public void startAction(Chef chef) {
        if (isWashing || dirtyPlates.isEmpty()) return;

        this.currentChef = chef;
        this.isWashing = true;
        this.currentChef.isBusy = true;

        // START SOUND
        washingSound.setFile(5);
        washingSound.play();
        washingSound.loop();

        // --- LOGIC RESUME ---
        final long timeAlreadySpent = (long) ((progress / 100.0) * TIME_PER_PLATE_MS);

        // --- CONCURRENCY: START THREAD ---
        Runnable washingTask = () -> {
            Logger.log("Washing started/resumed by " + Thread.currentThread().getName());

            while (!dirtyPlates.isEmpty()) {
                long currentPlateStartTime;
                
                // Logic Resume hanya berlaku untuk putaran pertama loop thread ini
                if (progress > 0) {
                     currentPlateStartTime = System.currentTimeMillis() - timeAlreadySpent;
                } else {
                     currentPlateStartTime = System.currentTimeMillis();
                }

                // Loop untuk 1 Piring
                while (progress < 100) {
                    // Cek Interupsi
                    if (!currentChef.isBusy) {
                        Logger.log("Washing PAUSED.");
                        isWashing = false;
                        washingSound.stop(); // STOP SOUND
                        return;
                    }

                    try {
                        Thread.sleep(50);
                        long elapsed = System.currentTimeMillis() - currentPlateStartTime;
                        progress = (int) ((elapsed / (double) TIME_PER_PLATE_MS) * 100);
                    } catch (InterruptedException e) { return; }
                }

                // Selesai 1 Piring
                processOnePlate();

                // RESET PROGRESS UNTUK PIRING BERIKUTNYA
                progress = 0;
                
                // Jeda sedikit antar piring
                try { Thread.sleep(200); } catch (InterruptedException e) {}
            }

            // Semua piring habis
            finishWashing();
        };

        washingThread = new Thread(washingTask, "Washing-Thread-" + chef.id);
        washingThread.start();
    }

    public void stopAction() {
        isWashing = false;
        progress = 0;
        washingSound.stop(); // STOP SOUND
        dirtyPlates.clear(); // Kosongkan antrian
        if (currentChef != null) {
            currentChef.isBusy = false;
            currentChef = null;
        }
    }

    private synchronized void processOnePlate() {
        if (!dirtyPlates.isEmpty()) {
            OBJ_Plate plate = dirtyPlates.pop();
            if (outputStation != null) {
                outputStation.addCleanPlate(plate);
                Logger.log("Plate cleaned and moved to output.");
            }
        }
    }

    private void finishWashing() {
        isWashing = false;
        progress = 0;
        washingSound.stop(); // STOP SOUND
        if (currentChef != null) {
            currentChef.isBusy = false;
            currentChef = null;
        }
        Logger.log("All plates washed.");
    }

    @Override
    public void update() {
        // Logic dihandle thread
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        super.draw(g2, gp);

        // Gambar Stack Piring
        if (!dirtyPlates.isEmpty()) {
            int yOffset = 0;
            for (OBJ_Plate p : dirtyPlates) {
                p.screenX = this.screenX;
                p.screenY = this.screenY - yOffset; 
                p.draw(g2, gp);
                yOffset += 4; 
            }
        }

        // Gambar Progress & Bubble
        if (progress > 0) {
            int barX = screenX;
            int barY = screenY + gp.tileSize + 5; 
            int barWidth = (int) ((progress / 100.0) * gp.tileSize);
            
            g2.setColor(Color.BLACK);
            g2.fillRect(barX, barY, gp.tileSize, 6);
            g2.setColor(new Color(0, 191, 255)); 
            g2.fillRect(barX, barY, barWidth, 6); 

            // Animasi Bubble Simpel (Pakai System time)
            long time = System.currentTimeMillis();
            g2.setColor(new Color(173, 216, 230)); 
            int y1 = screenY + 25 - (int)((time/50) % 20); 
            g2.fillOval(screenX + 10, y1, 8, 8);
            int y2 = screenY + 30 - (int)((time/60 + 10) % 25);
            g2.fillOval(screenX + 35, y2, 6, 6);
            g2.setColor(Color.WHITE);
            g2.drawOval(screenX + 10, y1, 8, 8);
            g2.drawOval(screenX + 35, y2, 6, 6);
        }
    }
}
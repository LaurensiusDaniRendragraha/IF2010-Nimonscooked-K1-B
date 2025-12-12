package object.stations;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

import main.GamePanel;
import main.Logger;
import main.Sound;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;
import object.items.kitchen_utensils.OBJ_FryingPan;

public class OBJ_CookingStation extends Station {
    
    private BufferedImage imageOff;
    private BufferedImage imageOn;
    
    // Threading di Station
    private Thread stationThread;
    private volatile boolean isHeating = false;
    private Sound cookingSound = new Sound();

    public OBJ_CookingStation() {
        super("Cooking Station");
        try {
            this.imageOff = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/cookingStation/cooking_station_off.png"));
            this.imageOn  = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/cookingStation/cooking_station_on.png"));
            this.image = imageOff; 
        } catch (IOException e) { e.printStackTrace(); }
    }

    @Override
    public void update() {
        // Cek apakah ada Panci di atas kompor
        if (this.itemOnTop instanceof OBJ_FryingPan) {
            OBJ_FryingPan pan = (OBJ_FryingPan) this.itemOnTop;
            
            // Jika Panci ada isinya DAN Thread belum jalan -> Start Thread
            if (!pan.getContents().isEmpty() && !isHeating) {
                startCookingThread(pan);
                this.image = imageOn; // Visual Nyala
            }
            // Jika Panci kosong tapi Thread jalan -> Stop Thread
            else if (pan.getContents().isEmpty() && isHeating) {
                stopCookingThread();
                this.image = imageOff;
            }
        } else {
            // Jika Panci diangkat -> Stop Thread
            if (isHeating) {
                stopCookingThread();
                this.image = imageOff;
            }
        }
    }

    private void startCookingThread(OBJ_FryingPan pan) {
        isHeating = true;
        
        // START SOUND
        cookingSound.setFile(4);
        cookingSound.play();
        cookingSound.loop();
        
        stationThread = new Thread(() -> {
            Logger.log("Stove ON.");
            long lastTime = System.currentTimeMillis();

            while (isHeating) {
                // Safety Check: Pastikan panci masih ada di atas station ini
                if (this.itemOnTop != pan || pan.getContents().isEmpty()) {
                    isHeating = false;
                    break;
                }

                long currentTime = System.currentTimeMillis();
                long elapsed = currentTime - lastTime;
                lastTime = currentTime;

                // Transfer panas ke Panci
                pan.simulateCooking(elapsed);

                try { Thread.sleep(100); } catch (InterruptedException e) { break; }
            }
            
            // STOP SOUND
            cookingSound.stop();
            Logger.log("Stove OFF.");
        }, "Stove-Thread");
        
        stationThread.start();
    }

    public void stopCookingThread() {
        isHeating = false;
        cookingSound.stop(); // Force Stop
        try {
            if (stationThread != null && stationThread.isAlive()) {
                stationThread.join(100);
            }
        } catch (InterruptedException e) {}
    }

    // ... (Method draw dan drawCookingUI TETAP SAMA seperti sebelumnya) ...
    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        if (image != null) g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
        if (itemOnTop != null) {
            itemOnTop.screenX = this.screenX;
            itemOnTop.screenY = this.screenY;
            itemOnTop.draw(g2, gp);
        }
    }

    public void drawCookingUI(Graphics2D g2, GamePanel gp) {
        if (itemOnTop instanceof OBJ_FryingPan) {
            OBJ_FryingPan pan = (OBJ_FryingPan) itemOnTop;
            if (!pan.getContents().isEmpty()) {
                double progress = pan.getCookProgress();
                Ingredient ing = pan.getContents().get(0);
                IngredientState state = ing.getIngredientState();

                if (state != IngredientState.BURNED) {
                    int barWidth = gp.tileSize;
                    int barHeight = 8;
                    int barX = screenX;
                    int barY = screenY - 15; 
                    g2.setColor(Color.WHITE); g2.fillRect(barX - 1, barY - 1, barWidth + 2, barHeight + 2);
                    g2.setColor(Color.DARK_GRAY); g2.fillRect(barX, barY, barWidth, barHeight);
                    int fillWidth = (int) (Math.min(progress, 1.0) * barWidth);
                    if (state == IngredientState.COOKED) {
                        g2.setColor(Color.GREEN); 
                        if (pan.isBurnedWarning()) g2.setColor(Color.ORANGE); 
                    } else { g2.setColor(Color.YELLOW); }
                    g2.fillRect(barX, barY, fillWidth, barHeight);
                }
                int iconX = screenX + gp.tileSize / 2 - 12; 
                int iconY = screenY - 35; 
                if (state == IngredientState.COOKED) {
                    g2.setColor(Color.GREEN); g2.fillOval(iconX, iconY, 24, 24);
                    g2.setColor(Color.WHITE); g2.setFont(new Font("Arial", Font.BOLD, 18)); g2.drawString("!", iconX + 9, iconY + 18);
                } else if (state == IngredientState.BURNED) {
                    g2.setColor(Color.RED); g2.fillOval(iconX, iconY, 24, 24);
                    g2.setColor(Color.WHITE); g2.setFont(new Font("Arial", Font.BOLD, 18)); g2.drawString("X", iconX + 6, iconY + 18);
                }
            }
        }
    }
}
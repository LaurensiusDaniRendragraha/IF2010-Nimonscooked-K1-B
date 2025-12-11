// ini class yang berisikan semua image Object Cooking Station.

package object.stations;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import main.GamePanel;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;
import object.items.kitchen_utensils.OBJ_FryingPan;

public class OBJ_CookingStation extends Station{
    
    private BufferedImage imageOff;
    private BufferedImage imageOn;
    
    public OBJ_CookingStation() {
        super("Cooking Station");

        try {
            this.imageOff = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/cookingStation/cooking_station_off.png"));
            this.imageOn  = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/cookingStation/cooking_station_on.png"));
            
            this.image = imageOff; // Default mati
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update() {
        // Default: Kompor Mati
        this.image = imageOff;

        if (this.itemOnTop instanceof OBJ_FryingPan) {
            OBJ_FryingPan pan = (OBJ_FryingPan) this.itemOnTop;
            
            // --- PERUBAHAN DISINI ---
            // HAPUS: pan.updateCookingProcess(); 
            // ALASAN: Panci sekarang punya Thread sendiri yang berjalan otomatis.
            // Station hanya bertugas mengecek visual (Nyala/Mati).
            
            // LOGIC VISUAL: Jika ada makanan di dalam pan, Kompor NYALA
            if (!pan.getContents().isEmpty()) {
                this.image = imageOn;
            }
        }
    }


    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        // 1. Gambar Station (Kompor)
        if (image != null) {
            g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
        }

        // 2. Gambar Item di atasnya (Panci)
        if (itemOnTop != null) {
            itemOnTop.screenX = this.screenX;
            itemOnTop.screenY = this.screenY;
            itemOnTop.draw(g2, gp);
        }
    }

    public void drawCookingUI(Graphics2D g2, GamePanel gp) {
        
        // Validasi: Hanya gambar UI jika ada Panci & Panci ada isinya
        if (itemOnTop instanceof OBJ_FryingPan) {
            OBJ_FryingPan pan = (OBJ_FryingPan) itemOnTop;
            
            if (!pan.getContents().isEmpty()) {
                
                // --- LOGIC GAMBAR UI (Progress Bar & Alert) ---
                // Method getCookProgress() di FryingPan sudah kita update 
                // agar mengambil data dari Thread variable, jadi ini aman.
                double progress = pan.getCookProgress();
                
                Ingredient ing = pan.getContents().get(0);
                IngredientState state = ing.getIngredientState();

                // A. PROGRESS BAR (Hanya jika belum gosong)
                if (state != IngredientState.BURNED) {
                    int barWidth = gp.tileSize;
                    int barHeight = 8;
                    int barX = screenX;
                    int barY = screenY - 15; 

                    // Background Putih (Border)
                    g2.setColor(Color.WHITE);
                    g2.fillRect(barX - 1, barY - 1, barWidth + 2, barHeight + 2);

                    // Background Abu (Isi Kosong)
                    g2.setColor(Color.DARK_GRAY);
                    g2.fillRect(barX, barY, barWidth, barHeight);

                    // Foreground (Isi Progress)
                    int fillWidth = (int) (Math.min(progress, 1.0) * barWidth);
                    
                    if (state == IngredientState.COOKED) {
                        g2.setColor(Color.GREEN); 
                        if (pan.isBurnedWarning()) g2.setColor(Color.ORANGE); 
                    } else {
                        g2.setColor(Color.YELLOW); 
                    }
                    
                    g2.fillRect(barX, barY, fillWidth, barHeight);
                }

                // B. ALERT ICON
                int iconX = screenX + gp.tileSize / 2 - 12; // Center
                int iconY = screenY - 35; 

                if (state == IngredientState.COOKED) {
                    g2.setColor(Color.GREEN);
                    g2.fillOval(iconX, iconY, 24, 24);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Arial", Font.BOLD, 18));
                    g2.drawString("!", iconX + 9, iconY + 18);
                } 
                else if (state == IngredientState.BURNED) {
                    g2.setColor(Color.RED);
                    g2.fillOval(iconX, iconY, 24, 24);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Arial", Font.BOLD, 18));
                g2.drawString("X", iconX + 6, iconY + 18);
                }
            }
        }
    }
}
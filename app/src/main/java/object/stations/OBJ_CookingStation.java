// ini class yang berisikan semua image Object Cooking Station.

package object.stations;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import main.GamePanel;
import object.items.kitchen_utensils.OBJ_FryingPan;

public class OBJ_CookingStation extends Station{
    
    private BufferedImage imageOff;
    private BufferedImage imageOn;

    // tipePosisi: 
    // 1 = Top Left (Uses img 1 & 2)
    // 2 = Top Right (Uses img 3 & 4)
    // 3 = Bottom Left (Uses img 5 & 6)
    // 4 = Bottom Right (Uses img 7 & 8)
    public OBJ_CookingStation(int tipePosisi) {
        super("Cooking Station");

        // LOAD KEDUA GAMBAR (NYALA & MATI) SESUAI POSISI
        try {
            String pathOff = "";
            String pathOn = "";

            switch (tipePosisi) {
                case 1: // Atas Kiri
                    pathOff = "/asset/stationsAsset/cookingStation/cooking_station1.png";
                    pathOn  = "/asset/stationsAsset/cookingStation/cooking_station2.png";
                    break;
                case 2: // Atas Kanan
                    pathOff = "/asset/stationsAsset/cookingStation/cooking_station3.png";
                    pathOn  = "/asset/stationsAsset/cookingStation/cooking_station4.png";
                    break;
                case 3: // Bawah Kiri
                    pathOff = "/asset/stationsAsset/cookingStation/cooking_station5.png";
                    pathOn = "/asset/stationsAsset/cookingStation/cooking_station6.png";
                    break;
                case 4: // Bawah Kanan
                    pathOff = "/asset/stationsAsset/cookingStation/cooking_station7.png";
                    pathOn = "/asset/stationsAsset/cookingStation/cooking_station8.png";
                    break;
            }
            
            if (!pathOff.isEmpty()) {
                this.imageOff = ImageIO.read(getClass().getResourceAsStream(pathOff));
                this.imageOn = ImageIO.read(getClass().getResourceAsStream(pathOn));
                this.image = imageOff; // Default State: Off
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void update() {
        // Default: Kompor Mati
        this.image = imageOff;

        if (this.itemOnTop instanceof OBJ_FryingPan) {
            OBJ_FryingPan pan = (OBJ_FryingPan) this.itemOnTop;
            
            // Update Logic Masak
            pan.updateCookingProcess(); 
            
            // LOGIC VISUAL: Jika ada makanan di dalam pan, Kompor NYALA
            if (!pan.getContents().isEmpty()) {
                this.image = imageOn;
            }
        }
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        // 1. Gambar Station (Kompor Nyala/Mati sudah dihandle di update)
        super.draw(g2, gp); // Gambar meja & panci (via Station.draw)

        // 2. Gambar Progress Bar
        if (itemOnTop instanceof OBJ_FryingPan) {
            OBJ_FryingPan pan = (OBJ_FryingPan) itemOnTop;
            
            if (!pan.getContents().isEmpty()) {
                // Ambil progress (0.0 - 1.0 atau lebih)
                double progress = pan.getCookProgress();
                
                // Batasi visual bar max 100% lebar tile
                int barWidth = (int) (Math.min(progress, 1.0) * gp.tileSize);

                // Background Bar
                g2.setColor(Color.BLACK);
                g2.fillRect(screenX, screenY - 10, gp.tileSize, 5);

                // Warna Bar: Hijau (Proses Masak), Merah (Warning Gosong)
                if (pan.isBurnedWarning()) {
                    g2.setColor(Color.RED);
                    // Logic bar gosong: hitung sisa waktu menuju burned
                    // (buat bar merah yang nambah???)
                } else {
                    g2.setColor(Color.GREEN);
                }

                // Draw Bar
                g2.fillRect(screenX, screenY - 10, barWidth, 5);
            }
        }
    }
}

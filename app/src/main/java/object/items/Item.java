package object.items;

import java.awt.Graphics2D;
import java.awt.Rectangle;

import main.GamePanel;
import object.GameObject;

public abstract class Item extends GameObject {
    // Items might have specific attributes like if they are burnt
    public boolean isHeld = false; 

    public Item (String name) {
        super.name = name;

        super.solidArea = new Rectangle(8, 8, 32, 32);
        
        super.solidAreaDefaultX = solidArea.x;
        super.solidAreaDefaultY = solidArea.y;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        if (image != null) {
            // --- FIX UKURAN GAMBAR ---
            // SEBELUMNYA: image.getWidth() * 3; (Cocok untuk gambar 16x16 -> 48x48)
            // SEKARANG: Gambar sudah 48x48. Jangan dikali 3 lagi.
            
            // Kita paksa ukurannya mengikuti ukuran Tile game (biasanya 48x48)
            int imageWidth = gp.tileSize; 
            int imageHeight = gp.tileSize;

            // Hitung posisi tengah (tetap berguna jika nanti ada gambar yang sedikit lebih kecil dari 48)
            int centeredX = screenX + (gp.tileSize - imageWidth) / 2;
            int centeredY = screenY + (gp.tileSize - imageHeight) / 2;

            g2.drawImage(image, centeredX, centeredY, imageWidth, imageHeight, null);
        }
    }
}
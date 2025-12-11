package object.items;

import java.awt.Graphics2D;
import main.GamePanel;
import object.GameObject;

public abstract class Item extends GameObject {
    // Items might have specific attributes like if they are burnt
    public boolean isHeld = false; 

    public Item (String name) {
        super.name = name;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        if (image != null) {
            // 1. Ambil ukuran asli gambar (misal 15x15 atau 20x20)
            // Kita kalikan dengan scale game (3) agar pixel art-nya tetap tajam
            // Jadi 15x15 pixel art -> 45x45 di layar
            int imageWidth = image.getWidth() * 3; // Asumsi scale game kamu 3
            int imageHeight = image.getHeight() * 3;

            // 2. Hitung posisi tengah agar item ada di center tile
            // Rumus: Posisi Awal + (Setengah Tile - Setengah Gambar)
            int centeredX = screenX + (gp.tileSize - imageWidth) / 2;
            int centeredY = screenY + (gp.tileSize - imageHeight) / 2;

            // 3. Gambar dengan ukuran yang sudah di-scale (bukan ditarik paksa ke 48x48)
            g2.drawImage(image, centeredX, centeredY, imageWidth, imageHeight, null);
        }
    }
}
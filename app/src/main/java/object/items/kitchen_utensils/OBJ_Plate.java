package object.items.kitchen_utensils;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import main.GamePanel;
import object.items.ingredients.Ingredient;

public class OBJ_Plate extends KitchenUtensil {
    
    private boolean isClean;

    private BufferedImage bunBawahImg;
    private BufferedImage bunAtasImg;

    public OBJ_Plate() {
        super("Plate");
        this.isClean = true;

        try {
            // Load gambar default plate
            super.image = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/plate/plate_clean.png"));
            
            // Load gambar pecahan Bun (Pastikan path ini sesuai dengan folder assetmu)
            bunBawahImg = ImageIO.read(getClass().getResourceAsStream("/asset/ingredientAsset/bun_bawah_raw.png"));
            bunAtasImg = ImageIO.read(getClass().getResourceAsStream("/asset/ingredientAsset/bun_atas_raw.png"));
            
        } catch (IOException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.out.println("Salah satu gambar Bun Bawah/Atas tidak ditemukan!");
        }
    }

    public boolean isClean() {
        return isClean;
    }

    public void setClean(boolean isClean) {
        this.isClean = isClean;

        // UBAH GAMBAR SESUAI STATUS
        try {
            if (isClean) {
                this.clearContents(); // Cleaning removes all food/trash
                super.image = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/plate/plate_clean.png"));
            } else {
                super.image = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/plate/plate_dirty.png"));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    // Helper to check if this is actually a "Dish" (has food)
    public boolean hasFood() {
        return !getContents().isEmpty();
    }

    public boolean canAddIngredient(Ingredient ing) {
        // Jika piring masih kosong, bahan PERTAMA harus "Bun"
        if (contents.isEmpty()) {
            if (ing.getName().equals("Bun")) {
                return true;
            } else {
                System.out.println("Plate requires Bun first!");
                return false;
            }
        }
        // Jika sudah ada isinya (berarti sudah ada Bun), bahan apapun boleh masuk
        return true; 
    }

    @Override
    public void addIngredient(Ingredient ingredient) {
        if (canAddIngredient(ingredient)) {
            super.addIngredient(ingredient);
        }
    }

        // --- VISUALISASI BURGER DINAMIS ---
    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        // 1. Gambar Piring (Base Layer)
        if (image != null) {
            g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
        }

        if (contents.isEmpty()) return;

        // Pisahkan Bun dari ingredient lain
        Ingredient bun = null;
        ArrayList<Ingredient> fillings = new ArrayList<>();

        for (Ingredient ing : contents) {
            if (ing.getName().equals("Bun")) {
                bun = ing;
            } else {
                fillings.add(ing);
            }
        }

        // --- LOGIKA PENGGAMBARAN ---
        
        // KASUS A: Cuma ada Bun (Belum ada isi)
        if (bun != null && fillings.isEmpty()) {
            // Gambar Bun Utuh (bun_raw) tepat di atas piring
            // Offset Y sedikit (-5) biar kelihatan duduk di piring
            if (bun.image != null) {
                g2.drawImage(bun.image, screenX, screenY - 5, gp.tileSize, gp.tileSize, null);
            }
        }
        
        // KASUS B: Ada Bun + Isi (Burger Mode)
        else if (bun != null && !fillings.isEmpty()) {
            
            // 1. Gambar Bun Bawah
            // Posisinya di dasar (sedikit di atas piring)
            if (bunBawahImg != null) {
                g2.drawImage(bunBawahImg, screenX, screenY - 2, gp.tileSize, gp.tileSize, null);
            }

            // 2. Gambar Isi Tengah (Meat, Lettuce, Cheese, dll)
            // Kita tumpuk ke atas.
            // Agar tidak menembus langit-langit tile, kita atur "kepadatan" tumpukan.
            
            int startY = screenY - 6; // Mulai sedikit di atas bun bawah
            int stackStep = 4; // Jarak antar ingredient (semakin kecil semakin rapat)
            
            // Jika isinya banyak (> 3), rapatkan jaraknya biar muat
            if (fillings.size() > 3) {
                stackStep = 3;
            }

            for (int i = 0; i < fillings.size(); i++) {
                Ingredient ing = fillings.get(i);
                if (ing.image != null) {
                    // Gambar ingredient
                    g2.drawImage(ing.image, screenX, startY - (i * stackStep), gp.tileSize, gp.tileSize, null);
                }
            }

            // 3. Gambar Bun Atas
            // Selalu di paling atas tumpukan terakhir
            int topY = startY - (fillings.size() * stackStep) - 2; 
            
            if (bunAtasImg != null) {
                g2.drawImage(bunAtasImg, screenX, topY, gp.tileSize, gp.tileSize, null);
            }
        }
    }
}
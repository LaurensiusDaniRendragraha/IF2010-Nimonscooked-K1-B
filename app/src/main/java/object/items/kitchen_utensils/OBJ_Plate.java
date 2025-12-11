package object.items.kitchen_utensils;

import java.awt.Graphics2D;
import java.io.IOException;

import javax.imageio.ImageIO;

import main.GamePanel;
import object.items.ingredients.Ingredient;

public class OBJ_Plate extends KitchenUtensil {
    
    private boolean isClean;

    public OBJ_Plate() {
        super("Plate");
        this.isClean = true;

        // LOAD IMAGE DEFAULT (BERSIH)
        try {
            super.image = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/plate/plate_clean.png"));
        } catch (IOException e) {
            e.printStackTrace();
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

    // --- VISUALISASI TUMPUKAN (STACKING) ---
    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        // 1. Gambar Piring (Base)
        if (image != null) {
            g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
        }

        // 2. Gambar Ingredients (Menumpuk ke atas)
        // Kita geser Y-nya ke atas sedikit demi sedikit (-5 pixel per item)
        int currentY = screenY; 

        int stackOffset = 6; 
        
        for (Ingredient ing : contents) {
            if (ing.image != null) {
                // Draw the ingredient
                // We subtract Y because in Java 2D, Y=0 is top. So "Up" is negative.
                g2.drawImage(ing.image, screenX, currentY, gp.tileSize, gp.tileSize, null);
                
                // Move the next item UP
                currentY -= stackOffset;
            }
        }
    }
}
package object.items.kitchen_utensils;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

import main.GamePanel;
import object.items.ingredients.Cookable;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;

public class OBJ_FryingPan extends KitchenUtensil implements CookingDevice {
    
    // HAPUS THREAD DARI SINI. Panci itu benda mati.
    
    // Simpan progress dalam miliseconds
    private double currentCookTimeMS = 0; 
    
    private final int COOK_TIME_MS = 12000; // 12 Detik Matang
    private final int BURN_TIME_MS = 24000; // 24 Detik Gosong (Total dari mentah)

    private String orientation;
    private BufferedImage imgEmpty, imgChopped, imgCooked, imgBurned;

    public OBJ_FryingPan(String orientation) {
        super("Frying Pan");
        this.orientation = orientation;
        try {
            imgEmpty   = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan_" + this.orientation + ".png"));
            imgChopped = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan_" + this.orientation + "_meat_chopped.png"));
            imgCooked  = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan_" + this.orientation + "_meat_cooked.png"));
            imgBurned  = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan_" + this.orientation + "_meat_burned.png"));
            super.image = imgEmpty;
        } catch (IOException e) { e.printStackTrace(); }
    }

    public boolean isPortable() { return true; }
    public int capacity() { return 1; }

    @Override
    public boolean canAccept(Ingredient ingredient) {
        if (!(ingredient instanceof Cookable)) return false;
        if (ingredient.getName().equals("Meat")) {
            // Terima CHOPPED (mentah) atau COOKED (mau digosongin)
            if (ingredient.getIngredientState() == IngredientState.RAW) {
                System.out.println("Meat must be chopped first!");
                return false;
            }
        }
        return true;
    }
    
    @Override
    public void addIngredient(Ingredient ingredient) {
        getContents().add(ingredient);
        
        // Cek state awal bahan untuk sinkronisasi timer
        if (ingredient.getIngredientState() == IngredientState.COOKED) {
            currentCookTimeMS = COOK_TIME_MS; // Mulai dari 12 detik
        } else if (ingredient.getIngredientState() == IngredientState.BURNED) {
            currentCookTimeMS = BURN_TIME_MS;
        } else {
            currentCookTimeMS = 0; // Mulai dari 0 (Chopped)
        }
    }

    // --- METHOD BARU: Dipanggil oleh CookingStation ---
    public void simulateCooking(long durationMS) {
        if (contents.isEmpty()) return;

        Ingredient ing = contents.get(0);
        currentCookTimeMS += durationMS;

        // Logic Perubahan State
        // 1. Matang
        if (currentCookTimeMS >= COOK_TIME_MS && currentCookTimeMS < BURN_TIME_MS) {
            if (ing.getIngredientState() != IngredientState.COOKED) {
                ing.setIngredientState(IngredientState.COOKED);
                System.out.println(ing.getName() + " is COOKED!");
            }
        } 
        // 2. Gosong
        else if (currentCookTimeMS >= BURN_TIME_MS) {
            if (ing.getIngredientState() != IngredientState.BURNED) {
                ing.setIngredientState(IngredientState.BURNED);
                System.out.println(ing.getName() + " is BURNED!");
            }
        }
    }

    @Override
    public void clearContents() {
        super.clearContents();
        currentCookTimeMS = 0; 
    }

    public double getCookProgress() {
        // Normalisasi 0.0 - 1.0 untuk UI
        if (currentCookTimeMS >= BURN_TIME_MS) return 1.0; // Full Gosong
        if (currentCookTimeMS >= COOK_TIME_MS) return (currentCookTimeMS - COOK_TIME_MS) / (double)(BURN_TIME_MS - COOK_TIME_MS); // Fase Gosong
        return currentCookTimeMS / (double)COOK_TIME_MS; // Fase Masak
    }
    
    public boolean isBurnedWarning() {
        return currentCookTimeMS > COOK_TIME_MS;
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        BufferedImage currentImage = imgEmpty; 

        if (!contents.isEmpty()) {
            Ingredient ing = contents.get(0);
            switch (ing.getIngredientState()) {
                case CHOPPED: currentImage = imgChopped; break;
                case COOKED:  currentImage = imgCooked; break;
                case BURNED:  currentImage = imgBurned; break;
                default:      currentImage = imgEmpty; break;
            }
        }

        if (currentImage != null) {
            int panW = gp.tileSize; // Gunakan ukuran Tile (48)
            int panH = gp.tileSize; // Gunakan ukuran Tile (48)
            int panX = screenX + (gp.tileSize - panW) / 2;
            int panY = screenY + (gp.tileSize - panH) / 2;
            g2.drawImage(currentImage, panX, panY, panW, panH, null);
        }
    }
}
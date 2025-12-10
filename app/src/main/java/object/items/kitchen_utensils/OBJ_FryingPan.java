package object.items.kitchen_utensils;

import java.awt.Graphics2D;
import java.io.IOException;

import javax.imageio.ImageIO;

import main.GamePanel;
import object.items.ingredients.Cookable;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;

public class OBJ_FryingPan extends KitchenUtensil implements CookingDevice {
    
    // Tambahkan Logic Timer
    private int cookingTimer = 0;
    private final int COOKED_TIME = 12 * 60; // 12 detik (asumsi 60 FPS)
    private final int BURNED_TIME = 24 * 60; // 24 detik

    public OBJ_FryingPan(int pilihan) {
        super("Frying Pan");
        switch (pilihan) {
            case 1:
                try {
                    // atas kiri
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan1.png"));
                } catch (IOException e) { 
                    e.printStackTrace(); 
                }
                break;
            case 2:
                try {
                    // atas kanan
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan2.png"));
                } catch (IOException e) { 
                    e.printStackTrace(); 
                }
                break;
            case 3:
                try {
                    // bawah kiri
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan3.png"));
                } catch (IOException e) { 
                    e.printStackTrace(); 
                }
                break;
            case 4:
                try {
                    // bawah kanan
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan4.png"));
                } catch (IOException e) { 
                    e.printStackTrace(); 
                }
                break;
            default:
                break;
        }
    }

    public boolean isPortable() { return true; }
    public int capacity() { return 1; }

    @Override
    public boolean canAccept(Ingredient ingredient) {
        // 1. Cek apakah bahan BISA dimasak (Implement Cookable)
        // Ini mencegah Lettuce/Cheese/Tomato masuk ke Pan
        if (!(ingredient instanceof Cookable)) {
            return false;
        }

        // 2. Validasi Aturan "Daging perlu dipotong, lalu dimasak"
        // Jika bahannya Meat, pastikan statenya sudah CHOPPED
        if (ingredient.getName().equals("Meat")) {
            if (ingredient.getIngredientState() != IngredientState.CHOPPED) {
                System.out.println("Meat must be chopped before cooking!");
                return false;
            }
        }

        return true;
    }
    
    @Override
    public void addIngredient(Ingredient ingredient) {
        getContents().add(ingredient);
    }

    public double getCookProgress() {
        if (cookingTimer == 0) return 0;
        
        // Return persentase menuju matang (0.0 - 1.0)
        // Jika sudah matang dan menuju gosong, bisa lebih dari 1.0
        return (double) cookingTimer / COOKED_TIME;
    }
    
    public boolean isBurnedWarning() {
        // Return true jika sudah matang dan sedang proses gosong
        return cookingTimer > COOKED_TIME;
    }

    // Method ini dipanggil oleh OBJ_CookingStation.update()
    public void updateCookingProcess() {
        if (contents.isEmpty()) {
            cookingTimer = 0;
            return;
        }

        Ingredient ing = contents.get(0); // Masak item pertama

        // Logic perubahan state
        if (ing.getIngredientState() != IngredientState.BURNED) {
            cookingTimer++;

            if (cookingTimer >= COOKED_TIME && cookingTimer < BURNED_TIME) {
                if (ing.getIngredientState() != IngredientState.COOKED) {
                    ing.setIngredientState(IngredientState.COOKED);
                    System.out.println(ing.getName() + " is now COOKED!");
                }
            } else if (cookingTimer >= BURNED_TIME) {
                if (ing.getIngredientState() != IngredientState.BURNED) {
                    ing.setIngredientState(IngredientState.BURNED);
                    System.out.println(ing.getName() + " is BURNED!");
                }
            }
        }
    }

    @Override
    public void clearContents() {
        super.clearContents();
        cookingTimer = 0; // Reset timer saat makanan diangkat
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        // 1. Gambar Panci
        if (this.image != null) {
            g2.drawImage(this.image, screenX, screenY, gp.tileSize, gp.tileSize, null);
        }

        // 2. Gambar Ingredient di dalam Panci
        if (!contents.isEmpty()) {
            Ingredient ing = contents.get(0);
            
            // Pastikan Ingredient punya gambar yang update (Raw/Cooked/Burned)
            // Method updateImage() di Ingredient harus dipanggil jika state berubah
            // Tapi biasanya Ingredient.draw() sudah handle pemilihan gambar
            
            // Trik Visual: Gambar ingredient sedikit lebih kecil atau pas di tengah
            // Karena ukuran tile sama (48x48), kita gambar ingredient tepat di atas panci (overlay)
            // Asumsi: Gambar Panci transparan di tengah, atau gambar Ingredient backgroundnya transparan.
            
            if (ing.image != null) {
                // Kita gambar ingredient di posisi yang sama dengan panci
                g2.drawImage(ing.image, screenX, screenY, gp.tileSize, gp.tileSize, null);
            }
        }
    }
}
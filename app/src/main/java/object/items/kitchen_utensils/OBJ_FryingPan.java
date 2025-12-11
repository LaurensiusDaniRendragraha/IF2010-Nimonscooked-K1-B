// package object.items.kitchen_utensils;

// import java.awt.Graphics2D;
// import java.awt.image.BufferedImage;
// import java.io.IOException;

// import javax.imageio.ImageIO;

// import main.GamePanel;
// import object.items.ingredients.Cookable;
// import object.items.ingredients.Ingredient;
// import object.items.ingredients.IngredientState;

// public class OBJ_FryingPan extends KitchenUtensil implements CookingDevice {
    
//     // Tambahkan Logic Timer
//     private int cookingTimer = 0;
//     private final int COOKED_TIME = 12 * 60; // 12 detik (asumsi 60 FPS)
//     private final int BURNED_TIME = 24 * 60; // 24 detik

//     // Orientation: 1 = Left, 2 = Right
//     private String orientation;

//     // Image Cache
//     private BufferedImage imgEmpty;
//     private BufferedImage imgChopped;
//     private BufferedImage imgCooked;
//     private BufferedImage imgBurned;

//     public OBJ_FryingPan(String orientation) {
//         super("Frying Pan");
//         this.orientation = orientation;
        
//         try {

//             // Load ALL images upfront
//             imgEmpty   = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan_" + this.orientation + ".png"));
//             imgChopped = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan_" + this.orientation + "_meat_chopped.png"));
//             imgCooked  = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan_" + this.orientation + "_meat_cooked.png"));
//             imgBurned  = ImageIO.read(getClass().getResourceAsStream("/asset/kitchenUtensilAsset/frying_pan_" + this.orientation + "_meat_burned.png"));
            
//             // Default image
//             super.image = imgEmpty;
//         } catch (IOException e) { 
//             e.printStackTrace(); 
//         }
//     }

//     public boolean isPortable() { return true; }
//     public int capacity() { return 1; }

//     @Override
//     public boolean canAccept(Ingredient ingredient) {
//         // 1. Cek apakah bahan BISA dimasak (Implement Cookable)
//         // Ini mencegah Lettuce/Cheese/Tomato masuk ke Pan
//         if (!(ingredient instanceof Cookable)) {
//             return false;
//         }

//         // 2. Validasi Aturan "Daging perlu dipotong, lalu dimasak"
//         // Jika bahannya Meat, pastikan statenya sudah CHOPPED
//         if (ingredient.getName().equals("Meat")) {
//             if (ingredient.getIngredientState() != IngredientState.CHOPPED) {
//                 System.out.println("Meat must be chopped before cooking!");
//                 return false;
//             }
//         }

//         return true;
//     }
    
//     @Override
//     public void addIngredient(Ingredient ingredient) {
//         getContents().add(ingredient);
//     }

//     public double getCookProgress() {
//         if (cookingTimer == 0) return 0;
//         // Return persentase menuju matang (0.0 - 1.0)
//         // Jika sudah matang dan menuju gosong, bisa lebih dari 1.0
//         return (double) cookingTimer / COOKED_TIME;
//     }
    
//     public boolean isBurnedWarning() {
//         // Return true jika sudah matang dan sedang proses gosong
//         return cookingTimer > COOKED_TIME;
//     }

//     // Method ini dipanggil oleh OBJ_CookingStation.update()
//     public void updateCookingProcess() {
//         if (contents.isEmpty()) {
//             cookingTimer = 0;
//             return;
//         }

//         Ingredient ing = contents.get(0); // Masak item pertama

//         // Logic perubahan state
//         if (ing.getIngredientState() != IngredientState.BURNED) {
//             cookingTimer++;

//             if (cookingTimer >= COOKED_TIME && cookingTimer < BURNED_TIME) {
//                 if (ing.getIngredientState() != IngredientState.COOKED) {
//                     ing.setIngredientState(IngredientState.COOKED);
//                     System.out.println(ing.getName() + " is now COOKED!");
//                 }
//             } else if (cookingTimer >= BURNED_TIME) {
//                 if (ing.getIngredientState() != IngredientState.BURNED) {
//                     ing.setIngredientState(IngredientState.BURNED);
//                     System.out.println(ing.getName() + " is BURNED!");
//                 }
//             }
//         }
//     }

//     @Override
//     public void clearContents() {
//         super.clearContents();
//         cookingTimer = 0; // Reset timer saat makanan diangkat
//     }

//     @Override
//     public void draw(Graphics2D g2, GamePanel gp) {
        
//         // 1. DETERMINE WHICH IMAGE TO DRAW
//         BufferedImage currentImage = imgEmpty; // Default empty

//         if (!contents.isEmpty()) {
//             Ingredient ing = contents.get(0);
            
//             // Check State
//             switch (ing.getIngredientState()) {
//                 case CHOPPED:
//                     currentImage = imgChopped;
//                     break;
//                 case COOKED:
//                     currentImage = imgCooked;
//                     break;
//                 case BURNED:
//                     currentImage = imgBurned;
//                     break;
//                 default:
//                     // Fallback if something weird happens (e.g. RAW meat forced in)
//                     currentImage = imgEmpty; 
//                     break;
//             }
//         }

//         // 2. DRAW THE PAN (With the correct state built-in)
//         if (currentImage != null) {
//             int panW = currentImage.getWidth() * 3;
//             int panH = currentImage.getHeight() * 3;
//             int panX = screenX + (gp.tileSize - panW) / 2;
//             int panY = screenY + (gp.tileSize - panH) / 2;
//             g2.drawImage(currentImage, panX, panY, panW, panH, null);
//         }
//     }
// }

package object.items.kitchen_utensils;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import main.GamePanel;
import main.Logger; // Pastikan pakai SimpleLogger yang baru dibuat
import object.items.ingredients.Cookable;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;

public class OBJ_FryingPan extends KitchenUtensil implements CookingDevice {
    
    // Threading Variables
    private Thread cookingThread;
    private volatile boolean isCooking = false;
    private volatile double cookProgress = 0; 
    
    private final int COOK_TIME_MS = 12000; // 12 Detik untuk Matang
    // Total waktu sampai gosong = Cook Time + Burn Time
    // Jadi kalau Burn Time juga 12 detik, totalnya 24 detik dari mentah.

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
        if (ingredient.getName().equals("Meat") && ingredient.getIngredientState() != IngredientState.CHOPPED && ingredient.getIngredientState() != IngredientState.COOKED) {
            // Izinkan CHOPPED (mentah potong) atau COOKED (matang mau digosongin)
            // Tolak RAW utuh atau BURNED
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
        startCookingThread(ingredient);
    }

    private void startCookingThread(Ingredient ing) {
        if (isCooking) return; 
        isCooking = true;

        Runnable cookTask = () -> {
            Logger.log("Frying Pan started cooking.");
            
            // --- LOGIC FIX: LANJUTKAN PROGRESS ---
            // Jika bahan sudah COOKED, kita anggap progress sudah 1.0 (12 detik)
            // Jadi kita kurangi startTime seolah-olah sudah dimasak 12 detik yang lalu.
            long initialOffset = 0;
            if (ing.getIngredientState() == IngredientState.COOKED) {
                initialOffset = COOK_TIME_MS; 
                Logger.log("Resuming cooking for Cooked item...");
            }
            
            long startTime = System.currentTimeMillis() - initialOffset;
            // -------------------------------------

            while (isCooking) {
                if (contents.isEmpty()) {
                    isCooking = false;
                    cookProgress = 0;
                    return;
                }

                // Cek ulang item (safety)
                Ingredient currentIng = contents.get(0);
                
                long elapsed = System.currentTimeMillis() - startTime;
                cookProgress = (double) elapsed / COOK_TIME_MS;

                // 1. Fase Matang (1.0 <= progress < 2.0)
                if (cookProgress >= 1.0 && cookProgress < 2.0) {
                    if (currentIng.getIngredientState() != IngredientState.COOKED) {
                        synchronized(this) { currentIng.setIngredientState(IngredientState.COOKED); }
                        Logger.log(currentIng.getName() + " is COOKED!");
                    }
                } 
                // 2. Fase Gosong (progress >= 2.0)
                else if (cookProgress >= 2.0) {
                    if (currentIng.getIngredientState() != IngredientState.BURNED) {
                        synchronized(this) { currentIng.setIngredientState(IngredientState.BURNED); }
                        Logger.log(currentIng.getName() + " is BURNED!");
                    }
                    // Opsional: Stop thread jika sudah gosong agar hemat resource
                    // isCooking = false; 
                }

                try { Thread.sleep(100); } catch (InterruptedException e) { return; }
            }
        };

        cookingThread = new Thread(cookTask, "Pan-Thread");
        cookingThread.start();
    }

    @Override
    public void clearContents() {
        // Urutan penting: Matikan flag dulu, baru clear list
        isCooking = false; 
        try {
            // Tunggu sebentar agar thread sadar dia harus berhenti (opsional tapi aman)
            if (cookingThread != null && cookingThread.isAlive()) {
                cookingThread.join(50); 
            }
        } catch (InterruptedException e) { e.printStackTrace(); }

        super.clearContents();
        cookProgress = 0;
    }

    public double getCookProgress() {
        if (cookProgress > 1.0) return cookProgress - 1.0; 
        return cookProgress; 
    }
    
    public boolean isBurnedWarning() {
        return cookProgress > 1.0;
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
            int panW = currentImage.getWidth() * 3;
            int panH = currentImage.getHeight() * 3;
            int panX = screenX + (gp.tileSize - panW) / 2;
            int panY = screenY + (gp.tileSize - panH) / 2;
            g2.drawImage(currentImage, panX, panY, panW, panH, null);
        }
    }
}
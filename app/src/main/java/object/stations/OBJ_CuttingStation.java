// package object.stations;

// import object.items.ingredients.Ingredient;
// import object.items.ingredients.IngredientState;
// import object.items.Item;
// import entity.chef.Chef;

// public class OBJ_CuttingStation extends Station {
//     private Ingredient currentIngredient;
//     private long cuttingStartTime;
//     private boolean inProgress;

//     public OBJ_CuttingStation(){
//         super("Cutting Station");
//         this.currentIngredient = null;
//         this.cuttingStartTime = 0;
//         this.inProgress = false;
//     }

//     public void startCutting(Ingredient ingredient){
//         if(inProgress){
//             return;
//         }

//         if(ingredient.getIngredientState() == IngredientState.RAW){
//             this.currentIngredient = ingredient;
//             this.cuttingStartTime = System.currentTimeMillis();
//             this.inProgress = true;

//             new Thread(new Runnable(){
//                 @Override
//                 public void run(){
//                     try {
//                         Thread.sleep(3000);
//                         currentIngredient.setIngredientState(IngredientState.CHOPPED);
//                     } catch (InterruptedException e) {
//                         e.printStackTrace();
//                     } finally{
//                         inProgress = false;
//                     }
//                 }
//             }).start();
//         }
//     }

//     public void resumeCutting(){
//         if(currentIngredient != null && currentIngredient.getIngredientState() == IngredientState.RAW && !inProgress){
//             startCutting(currentIngredient);
//         }
//     }

//     public void stopCutting(){
//         if(inProgress){
//             inProgress = false;
//         }
//     }

//     @Override
//     public void interact(Chef chef){
//         Item currentItem = chef.getCurrentItem();

//         if(currentItem instanceof Ingredient){
//             Ingredient ingredient = (Ingredient) currentItem;
//             startCutting(ingredient);
//         }
//     }
// }

package object.stations;

import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.awt.Graphics2D;
import java.io.IOException;
import javax.imageio.ImageIO;

import main.GamePanel;

public class OBJ_CuttingStation extends Station {
    
    public double cutProgress = 0; // 0 to 100
    // LOGIC SPEED:
    // Kita asumsikan Action akan memanggil ini setiap 100ms (mirip Washing).
    // Butuh 3 detik = 3000ms.
    // 3000ms / 100ms = 30 kali update.
    // 100% / 30 = ~3.34% per update.
    public final double CUT_STEP = 100.0 / 30.0; 

    private BufferedImage knifeEffectImage;

    public OBJ_CuttingStation() {
        super("Cutting Station");
        // Load image logic (simplified for brevity, keep your existing switch/if logic)
        try {
             super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/cuttingStation/cutting_station.png"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    // Method ini dipanggil berulang-ulang oleh CuttingAction
    public boolean processCutting() {
        if (itemOnTop instanceof Ingredient) {
            Ingredient ing = (Ingredient) itemOnTop;
            
            // Hanya bisa potong kalau masih RAW
            if (ing.getIngredientState() == IngredientState.RAW) {
                cutProgress += CUT_STEP;
                
                if (cutProgress >= 100) {
                    ing.setIngredientState(IngredientState.CHOPPED);
                    cutProgress = 0;
                    return true; // Selesai memotong
                }
            }
        } else {
            cutProgress = 0; // Reset jika item diambil saat memotong
        }
        return false; // Belum selesai
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp){
        // 1. Gambar Meja + Item di atasnya (Ingredient)
        super.draw(g2, gp); 

        // 2. Gambar Efek Memotong (Hanya jika ada progress)
        if (cutProgress > 0) {
            
            // --- A. PROGRESS BAR ---
            int barWidth = (int) (Math.min(cutProgress, 100.0) / 100.0 * gp.tileSize);
            
            // Background Bar (Hitam)
            g2.setColor(Color.BLACK);
            g2.fillRect(screenX, screenY - 10, gp.tileSize, 5);
            
            // Foreground Bar (Hijau)
            g2.setColor(Color.GREEN);
            g2.fillRect(screenX, screenY - 10, barWidth, 5);

            // --- B. ANIMASI PISAU (Optional) ---
            // Logic: Pisau naik turun berdasarkan waktu
            if (knifeEffectImage != null) {
                long time = System.currentTimeMillis();
                int offset = (int) (Math.sin(time * 0.02) * 5); // Naik turun 5 pixel
                
                // Gambar pisau sedikit di atas bahan
                g2.drawImage(knifeEffectImage, screenX, screenY - 20 + offset, gp.tileSize, gp.tileSize, null);
            }
        }
    }
}
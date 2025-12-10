// package actions;

// import entity.chef.Chef;
// import main.GamePanel;
// import object.items.ingredients.Ingredient;
// import object.items.ingredients.IngredientState;
// import object.stations.OBJ_CuttingStation;
// import object.stations.Station;

// public class CuttingAction extends Action {

//     private Station targetStation;

//     public CuttingAction(GamePanel gp, Chef chef, Station targetStation) {
//         super("Cutting", gp, chef);
//         this.targetStation = targetStation;
//     }

//     @Override
//     public boolean execute() {
//         // 1. Validasi Station
//         if (!(targetStation instanceof OBJ_CuttingStation)) return false;
//         OBJ_CuttingStation cutStation = (OBJ_CuttingStation) targetStation;

//         // 2. Validasi Item di Station (Harus RAW Ingredient)
//         if (cutStation.itemOnTop instanceof Ingredient) {
//             Ingredient ing = (Ingredient) cutStation.itemOnTop;
//             if (ing.getIngredientState() == IngredientState.RAW) {
                
//                 // 3. PROSES CUTTING (Busy State Logic)
//                 // Kita return true agar ChefUI tahu action ini sedang berjalan
//                 // ChefUI harus memanggil execute() terus menerus selama tombol ditekan
                
//                 boolean finished = cutStation.processCutting();
                
//                 if (finished) {
//                     System.out.println("Cutting Finished: " + ing.getName() + " is now CHOPPED");
//                     return false; // Stop action loop
//                 }
                
//                 System.out.println("Cutting... " + (int)cutStation.cutProgress + "%");
//                 return true; // Continue action (Busy State)
//             }
//         }
        
//         return false;
//     }
// }

package actions;

import entity.chef.Chef;
import main.GamePanel;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;
import object.stations.OBJ_CuttingStation;
import object.stations.Station;

public class CuttingAction extends Action {

    private Station targetStation;

    public CuttingAction(GamePanel gp, Chef chef, Station targetStation) {
        super("Cutting", gp, chef);
        this.targetStation = targetStation;
    }

    @Override
    public boolean execute() {
        // 1. Validasi Station
        if (!(targetStation instanceof OBJ_CuttingStation)) {
            return false;
        }
        
        OBJ_CuttingStation cutStation = (OBJ_CuttingStation) targetStation;

        // 2. Validasi Item (Harus RAW)
        if (cutStation.itemOnTop instanceof Ingredient) {
            Ingredient ing = (Ingredient) cutStation.itemOnTop;
            if (ing.getIngredientState() == IngredientState.RAW) {
                
                // 3. CEK APAKAH CHEF SUDAH SIBUK? asek
                if (chef.isBusy) return true; 

                // 4. JALANIN DI THREAD TERPISAH (BUSY TASK)
                chef.startBusyTask(() -> {
                    try {
                        // LOOP UTAMA: Jalan selama belum selesai DAN Chef masih sibuk (tidak gerak)
                        while (cutStation.cutProgress < 100 && chef.isBusy) {
                            
                            // Panggil logic hitungan di Station
                            boolean finished = cutStation.processCutting();
                            
                            if (finished) {
                                System.out.println("Cutting Finished!");
                                break; // Keluar loop
                            }

                            // Cek lagi apakah player mencoba membatalkan (bergerak)?
                            if (!chef.isBusy) {
                                System.out.println("Cutting Paused.");
                                return; // Keluar thread, progress tersimpan di station
                            }

                            // Tunggu 0.1 detik, idk bisa diubah sih nanti
                            Thread.sleep(100); 
                        }

                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                });

                return true; // Action berhasil dipicu
            }
        }
        return false;
    }
}
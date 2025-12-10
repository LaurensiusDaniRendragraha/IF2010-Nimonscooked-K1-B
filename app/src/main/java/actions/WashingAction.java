// package actions;

// import entity.chef.Chef;
// import main.GamePanel;
// import object.items.kitchen_utensils.OBJ_Plate;
// import object.stations.OBJ_WashingStation;
// import object.stations.Station;

// public class WashingAction extends Action {

//     private Station targetStation;

//     public WashingAction(GamePanel gp, Chef chef, Station targetStation) {
//         super("Washing", gp, chef);
//         this.targetStation = targetStation;
//     }

//     @Override
//     public boolean execute() {
//         if (!(targetStation instanceof OBJ_WashingStation)) return false;
//         OBJ_WashingStation washStation = (OBJ_WashingStation) targetStation;

//         // LOGIC 1: Drop Dirty Plate (Jika Chef bawa piring kotor)
//         if (chef.getHeldItem() instanceof OBJ_Plate) {
//             OBJ_Plate plate = (OBJ_Plate) chef.getHeldItem();
//             if (!plate.isClean()) {
//                 washStation.addDirtyPlate(plate);
//                 chef.setHeldItem(null);
//                 System.out.println("Dropped dirty plate into sink.");
//                 return false; // Action selesai (Drop instant)
//             }
//         }

//         // LOGIC 2: Wash Process (Jika tangan kosong atau tekan interact)
//         if (!washStation.dirtyPlates.isEmpty()) {
//             washStation.processWashing();
//             System.out.println("Washing... " + (int)washStation.washProgress + "%");
//             return true; // Return true untuk menahan Chef (Busy State)
//         }
        
//         // LOGIC 3: Take Clean Plate (Jika ada piring bersih & tangan kosong)
//         if (chef.getHeldItem() == null && !washStation.cleanPlates.isEmpty()) {
//             chef.setHeldItem(washStation.takeCleanPlate());
//             System.out.println("Took clean plate.");
//             return false;
//         }

//         return false;
//     }
// }

package actions;

import entity.chef.Chef;
import main.GamePanel;
import object.items.kitchen_utensils.OBJ_Plate;
import object.stations.OBJ_WashingStation;
import object.stations.OBJ_WashingStation_Output;
import object.stations.Station;

public class WashingAction extends Action {

    private Station targetStation;

    public WashingAction(GamePanel gp, Chef chef, Station targetStation) {
        super("Washing", gp, chef);
        this.targetStation = targetStation;
    }

    @Override
    public boolean execute() {

        if (!(targetStation instanceof OBJ_WashingStation)) { 
            // Cek Output Station logic
            if (targetStation instanceof OBJ_WashingStation_Output) {
                OBJ_WashingStation_Output outStation = (OBJ_WashingStation_Output) targetStation;
                if (chef.getHeldItem() == null && !outStation.cleanPlates.isEmpty()) {
                    chef.setHeldItem(outStation.takeCleanPlate());
                    System.out.println("Took clean plate.");
                    return true;
                }
            }
            return false; 
        }

        OBJ_WashingStation washStation = (OBJ_WashingStation) targetStation;

        // A. Taruh Plate Kotor
        if (chef.getHeldItem() instanceof OBJ_Plate) {
            OBJ_Plate plate = (OBJ_Plate) chef.getHeldItem();
            if (!plate.isClean()) {
                washStation.addDirtyPlate(plate);
                chef.setHeldItem(null);
                System.out.println("Dropped dirty plate.");
                return true; 
            }
        }

        // B. Proses nyuci piring
        if (!washStation.dirtyPlates.isEmpty() && chef.getHeldItem() == null) {
            
            if (chef.isBusy) {
                return true;
            }
            
            chef.startBusyTask(() -> {
                try {
                    // LOOP UTAMA: Selama masih ada piring kotor DAN Chef masih mau kerja (isBusy)
                    while (!washStation.dirtyPlates.isEmpty() && chef.isBusy) {
                        
                        System.out.println("Washing started/resumed at " + (int)washStation.washProgress + "%");
                        
                        // LOOP PROGRESS: Untuk 1 piring
                        while (washStation.washProgress < 100) {
                            
                            // Cek Pause (Player gerak)
                            if (!chef.isBusy) {
                                System.out.println("Washing Paused.");
                                return; // Keluar total
                            }

                            Thread.sleep(100); 
                            washStation.washProgress += washStation.WASH_STEP; // Pakai konstanta baru
                        }
                        
                        // Selesai 1 Piring
                        if (washStation.washProgress >= 100) {
                            OBJ_Plate plate = washStation.dirtyPlates.pop();
                            
                            if (washStation.outputStation != null) {
                                washStation.outputStation.addCleanPlate(plate);
                                System.out.println("Plate Cleaned!");
                            }
                            
                            // Reset Progress untuk piring berikutnya
                            washStation.washProgress = 0;
                            
                            // Jeda dikit antar piring biar ga instan banget (opsional)
                            Thread.sleep(200);
                        }
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            });
            
            return true;
        }
        return false;
    }
}
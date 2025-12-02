package actions;

import entity.chef.Chef;
import main.GamePanel;
import object.items.kitchen_utensils.OBJ_Plate;
import object.stations.OBJ_ServingCounter;
import object.stations.Station;

public class ServingAction extends Action {

    private Station targetStation;

    public ServingAction(GamePanel gp, Chef chef, Station targetStation) {
        super("Serving", gp, chef);
        this.targetStation = targetStation;
    }

    @Override
    public boolean execute() {
        // 1. Validasi Station
        if (!(targetStation instanceof OBJ_ServingCounter)) {
            return false;
        }
        
        OBJ_ServingCounter servingCounter = (OBJ_ServingCounter) targetStation;

        // 2. Validasi input: Chef harus bawa Plate yang ada isinya (Dish)
        if (chef.getHeldItem() instanceof OBJ_Plate) {
            OBJ_Plate plate = (OBJ_Plate) chef.getHeldItem();

            // 3. Validasi Input: Plate harus ada isinya (Dish)
            if (plate.hasFood()) {
                
                // 4. PROSES: Cek Order Manager
                // checkDish akan return true jika cocok, false jika salah (dan kurangi skor)
                boolean isDishCorrect = gp.orderManager.checkDish(plate);
                
                if (isDishCorrect) {
                    // Play sound eff sukses klo mau
                    // gp.playSE(successSound);
                } else {
                    // Play sound fail klo mau
                    // gp.playSE(failSound);
                }

                // 5. OUTPUT: Piring dikembalikan (Pending Dirty)
                // Apapun hasilnya (Benar/Salah), makanan hilang dan piring jadi kotor
                servingCounter.addPendingPlate(plate);
                
                // Lepas item dari tangan Chef
                chef.setHeldItem(null);
                
                System.out.println("Dish Served! Result: ");
                if (isDishCorrect) System.out.println("Order Served Correctly!");
                else System.out.println("Wrong Order! Penalty applied.");
                return true;
            }
        }
        
        return false;
        
    }
}
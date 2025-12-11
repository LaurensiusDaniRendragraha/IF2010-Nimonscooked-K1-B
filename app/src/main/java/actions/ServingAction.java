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
        if (!(targetStation instanceof OBJ_ServingCounter)) return false;
        
        OBJ_ServingCounter servingCounter = (OBJ_ServingCounter) targetStation;

        if (chef.getHeldItem() instanceof OBJ_Plate) {
            OBJ_Plate plate = (OBJ_Plate) chef.getHeldItem();

            if (plate.hasFood()) {
                // Cek Order
                boolean isDishCorrect = gp.orderManager.checkDish(plate);
                
                // Output Console
                System.out.println("Dish Served!");
                if (isDishCorrect) System.out.println("Result: CORRECT (+Score)");
                else System.out.println("Result: WRONG (-Score)");

                // --- TRIGGER THREAD DI STATION ---
                servingCounter.servePlate(plate);
                
                // Lepas item dari tangan Chef
                chef.setHeldItem(null);
                
                return true;
            }
        }
        return false;
    }
}
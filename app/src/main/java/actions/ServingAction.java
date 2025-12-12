package actions;

import order.Order;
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
                // 1. Cari Order yang cocok (JANGAN DI COMPLETE DULU)
                Order matchedOrder = gp.orderManager.findMatchingOrder(plate);
                
                if (matchedOrder != null) {
                    System.out.println("Valid Order found. Serving...");
                    // Kirim Order yang valid ke Station untuk diproses timer
                    servingCounter.servePlate(plate, matchedOrder);
                } else {
                    System.out.println("No matching order! Serving anyway (Penalty later).");
                    // Kirim null sebagai tanda salah resep
                    servingCounter.servePlate(plate, null);
                }
                
                chef.setHeldItem(null);
                return true;
            }
        }
        return false;
    }
}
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

        // 2. Validasi Item
        if (cutStation.itemOnTop instanceof Ingredient) {
            Ingredient ing = (Ingredient) cutStation.itemOnTop;
            
            // --- FIX: CEGAH BUN DIPOTONG ---
            if (ing.getName().equals("Bun")) {
                System.out.println("Cannot cut Bun!");
                return false;
            }
            // -------------------------------

            if (ing.getIngredientState() == IngredientState.RAW) {
                cutStation.startAction(chef, gp);
                return true; // Action berhasil dipicu
            }
        }
        return false;
    }
}
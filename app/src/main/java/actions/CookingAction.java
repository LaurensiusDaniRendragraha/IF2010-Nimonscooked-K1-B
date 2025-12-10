package actions;

import entity.chef.Chef;
import main.GamePanel;
import object.items.ingredients.Ingredient;
import object.items.kitchen_utensils.OBJ_FryingPan;
import object.stations.OBJ_CookingStation;
import object.stations.Station;

public class CookingAction extends Action {

    private Station targetStation;

    public CookingAction(GamePanel gp, Chef chef, Station targetStation) {
        super("Cooking", gp, chef);
        this.targetStation = targetStation;
    }

    @Override
    public boolean execute() {
        // Validasi: Harus Cooking Station
        if (!(targetStation instanceof OBJ_CookingStation)) {
            return false;
        }

        // Validasi: Harus ada alat masak (Frying Pan) di atas station
        if (!(targetStation.itemOnTop instanceof OBJ_FryingPan)) {
            System.out.println("Cooking Failed: No Cooking Utensil!");
            return false;
        }

        OBJ_FryingPan pan = (OBJ_FryingPan) targetStation.itemOnTop;
        
        // Cek apa yang dibawa Chef
        if (chef.getHeldItem() instanceof Ingredient) {
            Ingredient ing = (Ingredient) chef.getHeldItem();

            // Cek apakah Pan bisa menerima bahan ini
            if (pan.canAccept(ing)) {
                pan.addIngredient(ing);
                chef.setHeldItem(null); // Bahan pindah ke Pan
                
                // Trigger proses masak di Station/Pan
                // (Nanti di class OBJ_FryingPan harus ada logic timer)
                System.out.println("Cooking Started for: " + ing.getName());
                return true;
            }
        }

        return false;
    }
}
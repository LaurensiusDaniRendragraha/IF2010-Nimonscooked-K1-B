package actions;

import entity.chef.Chef;
import main.GamePanel;
import object.items.Item;
import object.items.ingredients.Ingredient;
import object.items.kitchen_utensils.KitchenUtensil;
import object.items.kitchen_utensils.OBJ_Plate;
import object.stations.Station;

public class AssemblyAction extends Action {

    private Station targetStation;

    public AssemblyAction(GamePanel gp, Chef chef, Station targetStation) {
        super("Assembly", gp, chef);
        this.targetStation = targetStation;
    }

    @Override
    public boolean execute() {
        Item heldItem = chef.getHeldItem();
        Item itemOnStation = targetStation.itemOnTop;

        // Chef bawa INGREDIENT -> Taruh ke PLATE di Station
        if (heldItem instanceof Ingredient && itemOnStation instanceof OBJ_Plate) {
            Ingredient ing = (Ingredient) heldItem;
            OBJ_Plate plate = (OBJ_Plate) itemOnStation;

            if (!plate.isClean()) return false;

            // Cek Aturan Bun First
            if (plate.canAddIngredient(ing)) {
                plate.addIngredient(ing);
                chef.setHeldItem(null); // Ingredient pindah dari tangan ke piring
                System.out.println("Assembly: Added " + ing.getName() + " to Station Plate");
                return true;
            }
            return false;
        }

        // Chef bawa PLATE -> Ambil INGREDIENT di Station
        if (heldItem instanceof OBJ_Plate && itemOnStation instanceof Ingredient) {
            OBJ_Plate plate = (OBJ_Plate) heldItem;
            Ingredient ing = (Ingredient) itemOnStation;
            
            if (!plate.isClean()) return false; 

            if (plate.canAddIngredient(ing)) {
                plate.addIngredient(ing);
                targetStation.itemOnTop = null; // Ingredient di meja hilang (masuk piring)
                
                // Sesuai deskripsi: "Plating dilakukan di tempat item berada"
                // Karena item ada di station, kita taruh piringnya di station
                targetStation.itemOnTop = plate;
                chef.setHeldItem(null);
                
                System.out.println("Assembly: Plate took Ingredient (Placed on Station)");
                return true;
            }
            return false;
        }

        // Chef bawa PLATE -> Ambil isi UTENSIL (Pan/Pot) di Station
        if (heldItem instanceof OBJ_Plate && itemOnStation instanceof KitchenUtensil) {
            OBJ_Plate plate = (OBJ_Plate) heldItem;
            KitchenUtensil utensil = (KitchenUtensil) itemOnStation;

            if (!plate.isClean()) return false;
            if (utensil.getContents().isEmpty()) return false;

            // Cek apakah isi utensil valid masuk piring (Bun check)
            // Kita cek item pertama di utensil
            Ingredient firstIng = utensil.getContents().get(0);
            if (!plate.canAddIngredient(firstIng)) return false;

            // Pindahkan semua isi
            for (Ingredient ing : utensil.getContents()) {
                plate.addIngredient(ing);
            }
            utensil.clearContents(); 

            // Sesuai deskripsi: "Plating dilakukan di inventory chef"
            // Piring tetap di tangan
            System.out.println("Assembly: Plate took Pan contents (Held)");
            return true;
        }

        // Chef bawa UTENSIL (Pan/Pot) -> Tuang ke PLATE di Station
        if (heldItem instanceof KitchenUtensil && itemOnStation instanceof OBJ_Plate) {
            KitchenUtensil utensil = (KitchenUtensil) heldItem;
            OBJ_Plate plate = (OBJ_Plate) itemOnStation;

            if (!plate.isClean()) return false;
            if (utensil.getContents().isEmpty()) return false;

            Ingredient firstIng = utensil.getContents().get(0);
            if (!plate.canAddIngredient(firstIng)) return false;

            for (Ingredient ing : utensil.getContents()) {
                plate.addIngredient(ing);
            }
            utensil.clearContents();
            
            System.out.println("Assembly: Pan poured into Station Plate");
            return true;
        }

        return false;
    }
}
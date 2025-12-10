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

        // KONDISI 1: Chef bawa Piring Bersih, Station ada Ingredient (Raw/Chopped)
        if (heldItem instanceof OBJ_Plate && itemOnStation instanceof Ingredient) {
            OBJ_Plate plate = (OBJ_Plate) heldItem;
            
            if (!plate.isClean()) return false; // Gagal: Piring kotor

            // Pindahkan ingredient dari station ke piring di tangan
            plate.addIngredient((Ingredient) itemOnStation);
            targetStation.itemOnTop = null; // Station jadi kosong
            
            // Sesuai deskripsi: "diletakkan di [A], [C], atau [I]"
            // Artinya setelah plating, piring ditaruh di station tersebut
            targetStation.itemOnTop = plate;
            chef.setHeldItem(null);
            
            System.out.println("Plating Success: Ingredient to Plate (Placed on Station)");
            return true;
        }

        // KONDISI 2: Chef bawa Piring Bersih, Station ada Utensil (Pan/Pot) berisi Ingredient
        if (heldItem instanceof OBJ_Plate && itemOnStation instanceof KitchenUtensil) {
            OBJ_Plate plate = (OBJ_Plate) heldItem;
            KitchenUtensil utensil = (KitchenUtensil) itemOnStation;

            if (!plate.isClean()) return false;
            if (utensil.getContents().isEmpty()) return false;

            // Pindahkan isi utensil ke piring
            for (Ingredient ing : utensil.getContents()) {
                plate.addIngredient(ing);
            }
            utensil.clearContents(); // Utensil jadi kosong

            // Sesuai deskripsi: "diletakkan di inventori chef"
            // Karena piring sudah di tangan, tidak perlu ubah apa-apa
            System.out.println("Plating Success: Utensil Content to Plate (Held by Chef)");
            return true;
        }

        // KONDISI 3: Chef bawa Utensil berisi Ingredient, Station ada Piring Bersih
        if (heldItem instanceof KitchenUtensil && itemOnStation instanceof OBJ_Plate) {
            KitchenUtensil utensil = (KitchenUtensil) heldItem;
            OBJ_Plate plate = (OBJ_Plate) itemOnStation;

            if (!plate.isClean()) return false;
            if (utensil.getContents().isEmpty()) return false;

            // Pindahkan isi utensil ke piring di station
            for (Ingredient ing : utensil.getContents()) {
                plate.addIngredient(ing);
            }
            utensil.clearContents(); // Utensil di tangan jadi kosong
            
            System.out.println("Plating Success: Hand Utensil to Station Plate");
            return true;
        }

        return false; // Tidak ada kondisi yang terpenuhi
    }
}
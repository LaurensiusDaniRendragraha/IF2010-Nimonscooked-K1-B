package actions;

import entity.chef.Chef;
import main.GamePanel;
import object.items.kitchen_utensils.KitchenUtensil;
import object.stations.OBJ_TrashStation;
import object.stations.Station;

public class TrashAction extends Action {

    private Station targetStation;

    public TrashAction(GamePanel gp, Chef chef, Station targetStation) {
        super("Trash", gp, chef);
        this.targetStation = targetStation;
    }

    @Override
    public boolean execute() {
        if (!(targetStation instanceof OBJ_TrashStation)) {
            return false;
        }
        
        OBJ_TrashStation trashStation = (OBJ_TrashStation) targetStation; // Cast ke object spesifik

        if (chef.getHeldItem() != null) {
            // Jika Utensil (Piring/Panci), kosongkan isinya saja
            if (chef.getHeldItem() instanceof KitchenUtensil) {
                KitchenUtensil utensil = (KitchenUtensil) chef.getHeldItem();
                if (!utensil.getContents().isEmpty()) {
                    utensil.clearContents();
                    
                    // TRIGGER ANIMASI
                    trashStation.openLid(); 
                    gp.playSE(6); // TRASH SOUND
                    
                    System.out.println("Trashed contents of " + utensil.name);
                    return true;
                }
            } 
            // Jika Ingredient/Item biasa, hapus itemnya
            else {
                System.out.println("Trashed " + chef.getHeldItem().name);
                chef.setHeldItem(null);
                
                // TRIGGER ANIMASI
                trashStation.openLid();
                gp.playSE(6); // TRASH SOUND
                
                return true;
            }
        }
        return false;
    }
}
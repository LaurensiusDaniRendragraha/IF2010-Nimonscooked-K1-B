package actions;

import entity.chef.Chef;
import main.GamePanel;
import object.stations.OBJ_WashingStation;
import object.stations.Station;

public class WashingAction extends Action {

    private Station targetStation;

    public WashingAction(GamePanel gp, Chef chef, Station targetStation) {
        super("Washing", gp, chef);
        this.targetStation = targetStation;
    }

    @Override
    public boolean execute() {
        if (!(targetStation instanceof OBJ_WashingStation)) return false;
        
        OBJ_WashingStation washStation = (OBJ_WashingStation) targetStation;

        // Syarat: Ada piring kotor & Tangan kosong
        if (!washStation.dirtyPlates.isEmpty() && chef.getHeldItem() == null) {
            
            // TRIGGER: Nyalakan mesin
            washStation.startAction(chef);
            
            return true;
        }
        return false;
    }
}
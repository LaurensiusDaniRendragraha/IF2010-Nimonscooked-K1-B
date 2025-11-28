package object.stations;

import java.util.Stack;

import object.items.kitchen_utensils.OBJ_Plate;

public class PlateStorage extends Station {
    private Stack<OBJ_Plate> stack;

    public PlateStorage() {
        super("Plate Storage");
        this.stack = new Stack<>();
        initializePlates(4);
    }

    public void initializePlates(int numPlates) {
        for(int i = 0; i < numPlates; i++){
            stack.push(new OBJ_Plate());
        }
    }

    public OBJ_Plate takePlate() {
        if(stack.isEmpty()){
            return null;
        }

        OBJ_Plate top = stack.peek();
        if(!top.isClean()){
            return null;
        }
    }

    public void addPlate(OBJ_Plate dirtyPlate) {
        stack.push(dirtyPlate);
    }
}
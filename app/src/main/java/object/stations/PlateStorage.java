package object.stations;

import java.util.Stack;

import object.items.kitchen_utensils.Plate;

public class PlateStorage extends Station {
    private Stack<Plate> stack;

    public PlateStorage() {
        super("Plate Storage");
        this.stack = new Stack<>();
        initializePlates(4);
    }

    public void initializePlates(int numPlates) {
        for(int i = 0; i < numPlates; i++){
            stack.push(new Plate());
        }
    }

    public Plate takePlate() {
        if(stack.isEmpty()){
            return null;
        }

        Plate top = stack.peek();
        if(!top.isClean()){
            return null;
        }
    }

    public void addPlate(Plate dirtyPlate) {
        stack.push(dirtyPlate);
    }
}
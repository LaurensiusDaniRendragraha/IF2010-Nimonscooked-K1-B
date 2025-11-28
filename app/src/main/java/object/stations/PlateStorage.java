package object.stations;

import java.util.Stack;

import object.items.kitchen_utensils.OBJ_Plate;
import entity.chef.Chef;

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

    public OBJ_Plate takePlate() {          //logikanya dia ga peduli ga sih ktoro ato bersih
        if(stack.isEmpty()){                //intinya ambil plate di stack paling atas
            return null;
        }
        return stack.pop();
    }

    public void addPlate(OBJ_Plate dirtyPlate) {    //LIFO kl ada piring kotor taro paling atas
        stack.push(dirtyPlate);
    }

    @Override
    public void interact(Chef chef){
        OBJ_Plate plate = takePlate();
        if(plate != null){
            chef.setCurrentItem(plate);
        }
    }
}
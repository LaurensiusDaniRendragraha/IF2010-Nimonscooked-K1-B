package object.stations;

import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;

public class CuttingStation extends Station {
    private Ingredient currentIngredient;
    private long cuttingStartTime;
    private boolean inProgress;

    public CuttingStation(){
        super("Cutting Station");
        this.currentIngredient = null;
        this.cuttingStartTime = 0;
        this.inProgress = false;
    }

    public void startCutting(Ingredient ingredient){
        if(inProgress){
            return;
        }

        if(ingredient.getIngredientState() == IngredientState.RAW){
            this.currentIngredient = ingredient;
            this.cuttingStartTime = System.currentTimeMillis();
            this.inProgress = true;

            new Thread(new Runnable(){
                @Override
                public void run(){
                    try {
                        Thread.sleep(3000);
                        currentIngredient.setIngredientState(IngredientState.CHOPPED);
                    } catch (InterruptedException e) {
                    } finally{
                        inProgress = false;
                    }
                }
            }).start();
        }
    }

    public void resumeCutting(){
        if(currentIngredient != null && currentIngredient.getIngredientState() == IngredientState.RAW && !inProgress){
            startCutting(currentIngredient);
        }
    }

    public void stopCutting(){
        if(inProgress){
            inProgress = false;
        }
    }
}
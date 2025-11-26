package object.items.kitchen_utensils;

import object.items.ingredients.Choppable;
import object.items.ingredients.Ingredient;

public class OBJ_FryingPan extends KitchenUtensil implements CookingDevice {
    public OBJ_FryingPan() {
        super("Frying Pan");
    }

    public boolean isPortable() {
        return true;
    }

    public int capacity() {
        return 1;
    }

    @Override
    public boolean canAccept(Ingredient ingredient) {
        return ingredient instanceof Choppable;
    }
    
    @Override
    public void addIngredient(Ingredient ingredient) {
        getContents().add(ingredient);
    }

}
package object.items;

import object.items.ingredients.Ingredient;
import object.items.ingredients.Choppable;

public class FryingPan extends KitchenUtensil implements CookingDevice {
    public FryingPan() {
        super("Frying Pan");
    }

    public void addIngredient(Ingredient ingredient) {
        getContents().add(ingredient);
    }

    public boolean isPortable() {
        return true;
    }

    public int capacity() {
        return 1;
    }

    public boolean canAccept(Ingredient ingredient) {
        return ingredient instanceof Choppable;
    }

}
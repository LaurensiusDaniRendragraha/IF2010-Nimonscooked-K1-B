package object.items.kitchen_utensils;

import java.util.ArrayList;
import java.util.List;
import object.items.Item;
import object.items.ingredients.Ingredient;

public abstract class KitchenUtensil extends Item {
    // Changed Set to List to keep order of stacking (Bun bottom first, etc)
    protected List<Ingredient> contents; 

    public KitchenUtensil(String name) {
        super(name);
        this.contents = new ArrayList<>();
    }

    public List<Ingredient> getContents() {
        return this.contents;
    }

    public void addIngredient(Ingredient ingredient) {
        this.contents.add(ingredient);
    }

    public void clearContents() {
        this.contents.clear();
    }
}
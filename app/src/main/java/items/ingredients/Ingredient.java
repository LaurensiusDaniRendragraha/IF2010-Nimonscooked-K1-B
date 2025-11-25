package items.ingredients;

import items.Item;

public abstract class Ingredient extends Item{
    private IngredientState state;

    public Ingredient(String name, IngredientState state) {
        super(name);
        this.state = state;
    }

    public IngredientState getIngredientState() {
        return this.state;
    }

    public void setIngredientState(IngredientState state) {
        this.state = state;
    }
}
package object.items.ingredients;

public class Tomato extends Ingredient implements Choppable {
    public Tomato() {
        super("Tomato", IngredientState.RAW);
    }
}
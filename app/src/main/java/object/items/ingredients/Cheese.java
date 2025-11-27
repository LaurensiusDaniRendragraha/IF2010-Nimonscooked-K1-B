package object.items.ingredients;

public class Cheese extends Ingredient implements Choppable {
    public Cheese() {
        super("Cheese", IngredientState.RAW);
    }
}
package object.items.ingredients;

public class Lettuce extends Ingredient implements Choppable {
    public Lettuce() {
        super("Lettuce", IngredientState.RAW);
    }
}
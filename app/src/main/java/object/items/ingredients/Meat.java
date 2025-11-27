package object.items.ingredients;

public class Meat extends Ingredient implements Choppable, Cookable {
    public Meat() {
        super("Meat", IngredientState.RAW);
    }
}
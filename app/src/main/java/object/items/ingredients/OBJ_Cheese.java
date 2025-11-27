package object.items.ingredients;

public class OBJ_Cheese extends Ingredient implements Choppable {
    public OBJ_Cheese() {
        super("Cheese", IngredientState.RAW);
    }
}
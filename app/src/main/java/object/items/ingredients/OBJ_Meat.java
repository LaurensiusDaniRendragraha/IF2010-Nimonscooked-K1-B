package object.items.ingredients;

public class OBJ_Meat extends Ingredient implements Choppable, Cookable {
    public OBJ_Meat() {
        super("Meat", IngredientState.RAW);
    }
}
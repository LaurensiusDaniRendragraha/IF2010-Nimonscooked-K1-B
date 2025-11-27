package object.items.kitchen_utensils;

import object.items.ingredients.Ingredient;

public interface CookingDevice {
    public boolean isPortable();
    public int capacity();
    public boolean canAccept(Ingredient ingredient);
    public void addIngredient(Ingredient ingredient);
}
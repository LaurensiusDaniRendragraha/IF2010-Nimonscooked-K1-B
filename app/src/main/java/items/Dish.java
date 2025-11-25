package items;

import java.util.ArrayList;

import items.ingredients.Ingredient;

import java.util.List;

public class Dish extends Item{
    private List<Ingredient> components;

    public Dish(String name) {
        super("Dish");
        this.components = new ArrayList<>();
    }

    public void addComponenet(Ingredient ingredient){
        this.components.add(ingredient);
    }
}
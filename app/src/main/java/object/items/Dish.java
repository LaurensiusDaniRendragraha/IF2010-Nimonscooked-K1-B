package object.items;

import java.util.ArrayList;

import java.util.List;

import object.items.ingredients.Ingredient;

public class Dish extends Item{
    private List<Ingredient> components;

    public Dish(String name) {
        super(name);
        this.components = new ArrayList<>();
    }

    public List<Ingredient> getComponents() {
        return this.components;
    }

    public void addComponenet(Ingredient ingredient){
        this.components.add(ingredient);
    }
}
package object.items;

import object.items.ingredients.Ingredient;
import java.util.HashSet;
import java.util.Set;

public abstract class KitchenUtensil extends Item {
    private Set<Ingredient> contents;

    public KitchenUtensil(String name) {
        super(name);
        this.contents = new HashSet<>();
    }

    public Set<Ingredient> getContents() {
        return new HashSet<>(this.contents);
    }

    public void clearContents() {
        this.contents.clear();
    }
}
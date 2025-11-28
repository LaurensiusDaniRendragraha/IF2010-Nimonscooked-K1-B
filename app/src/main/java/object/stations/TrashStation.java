package object.stations;

import entity.chef.Chef;
import object.items.Item;
import object.items.ingredients.Ingredient;
import object.items.kitchen_utensils.KitchenUtensil;

public class TrashStation extends Station {
    public TrashStation() {
        super("Trash Station");
    }

    @Override
    public void interact(Chef chef) {
        Item currentItem = chef.getCurrentItem();

        if(currentItem == null){
            return;
        }

        if(currentItem instanceof KitchenUtensil){
            KitchenUtensil utensil = (KitchenUtensil) currentItem;
            utensil.clearContents();
        } else if(currentItem instanceof Ingredient){
            chef.setCurrentItem(null);
        }
    }
}
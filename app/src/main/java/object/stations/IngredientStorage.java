package object.stations;

import entity.chef.Chef;
import object.items.Item;
import object.items.ingredients.Ingredient;

public class IngredientStorage extends Station{
    private Ingredient storedIngredient;
    private Item topItem;

    public IngredientStorage(Ingredient ingredient){
        super("Ingredient Storage");
        this.storedIngredient = ingredient;
        this.topItem = null;
    }

    public void storeItem(Item item){
        this.topItem = item;
    }

    public Ingredient takeIngredient(){
        if(storedIngredient == null){
            return null;
        }
        return storedIngredient;
    }

    @Override
    public void interact(Chef chef){
        Item currentItem = chef.getCurrentItem();

        if(currentItem != null){
            storeItem(currentItem);
            chef.setCurrentItem(null);
        } else{
            if(topItem != null){
                topItem = null;
                chef.setCurrentItem(topItem);
            } else{
                Ingredient ingredient = takeIngredient();
                if(ingredient != null){
                    chef.setCurrentItem(ingredient);
                }
            }
        }
    }
}
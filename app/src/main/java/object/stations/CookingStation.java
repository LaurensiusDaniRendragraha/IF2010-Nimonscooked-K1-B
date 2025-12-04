// ini class yang berisikan semua image Object Cooking Station.

package object.stations;

import java.io.IOException;

import javax.imageio.ImageIO;

import object.stations.Station;
import entity.chef.Chef;
import object.items.kitchen_utensils.KitchenUtensil;
import object.items.ingredients.Cookable;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;

public class CookingStation extends Station {
    
    public CookingStation(int pilihan) {
        super.name = "Cooking Station";
        if (pilihan == 1) {
            try {
                super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/cooking_station1_1.png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        else if (pilihan == 2) {
            try {
                super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/cooking_station2_1.png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        super.collision = true;
    }

    private KitchenUtensil utensil;
    private Ingredient currentIngredient;
    private long cookingStartTime;

    public CookingStation() {
        super("Cooking Station");
        this.utensil = null;
        this.currentIngredient= null;
        this.cookingStartTime = 0;
    }

    public void placeUtensil(KitchenUtensil utensil) {
        this.utensil = utensil;
    }

    @Override
    public void interact(Chef chef) {
    if (chef.getCurrentItem() == null) {
        if (this.utensil != null) {
            chef.setCurrentItem(this.utensil);
            this.utensil = null;
            }
            return;
        }

    if (chef.getCurrentItem() instanceof KitchenUtensil) {
        if (this.utensil == null) {
            this.utensil = (KitchenUtensil) chef.getCurrentItem();
            chef.setCurrentItem(null);
            }
        return;
        }

    if (chef.getCurrentItem() instanceof Ingredient && this.utensil != null) {
        Ingredient ingredient = (Ingredient) chef.getCurrentItem();
        if (ingredient instanceof Cookable) {
            this.currentIngredient = ingredient;
            this.cookingStartTime = System.currentTimeMillis();
            ingredient.setIngredientState(IngredientState.COOKING);
            chef.setCurrentItem(null);
            }
        }
    }

    public void checkCookingTime() {
        if(currentIngredient == null) {
            return;
        }

        long currentTime = System.currentTimeMillis();          //simpen waktu current
        long cookTime = currentTime - cookingStartTime;

        if(cookTime >= 12000 && cookTime <= 24000){
            currentIngredient.setIngredientState(IngredientState.COOKED);   //antara 12s - 24s COOKED
        } else if(cookTime > 24000){
            currentIngredient.setIngredientState(IngredientState.BURNED);   //lebih dari 24s BURNED
        }
    }

    private void removeIngredient(){
        if(currentIngredient != null){
            currentIngredient = null;
        }
    }
}
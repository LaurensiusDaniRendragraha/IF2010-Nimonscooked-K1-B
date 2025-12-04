
// ini class yang berisikan semua image Object Assembly Station.

package object.stations;

import java.io.IOException;

import javax.imageio.ImageIO;

import object.stations.Station;
import entity.chef.Chef;
import object.items.Item;
import object.items.kitchen_utensils.OBJ_Plate;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;
import object.items.Dish;
import object.items.kitchen_utensils.KitchenUtensil;

public class AssemblyStation extends Station{
    
    // For GUI
    public AssemblyStation(int pilihan) {
        super.name = "Assembly Station";
        switch (pilihan) {
            case 1:
                // Assembly Station yang bisa diakses chef jika ia melihat ke atas
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station1.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 2:
                // corner Assembly Station yang tidak bisa dikases chef (sudut kiri atas)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station2.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 3:
                // corner Assembly Station yang tidak bisa diakses chef (sudut kanan atas)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station3.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 4:
                // corner Assembly Station yang tidak bisa diakses chef (sudut kiri bawah)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station4.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 5:
                // corner Assembly Station yang tidak bisa diakses chef (sudut kanan bawah)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station5.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 6:
                // corner Assembly Station yang bisa diakses chef jika ia melihat ke kiri
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station6.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 7:
                // corner Assembly Station yang tidak bisa diakses chef (sudut kanan bawah)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station7.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
        }

        super.collision = true;
    }
    
    // Functionality
    private Item storedItem;

    public AssemblyStation() {
        super("Assembly Station");
    }

    public void placePlate(Chef chef, OBJ_Plate plate){
        this.storedItem = plate;
        chef.setCurrentItem(null);
    }

    public void plateDish(Chef chef){
        if(storedItem instanceof OBJ_Plate){
            OBJ_Plate plate = (OBJ_Plate) storedItem;
            if(!plate.isClean()){
                return;
            }

            Item currentItem = chef.getCurrentItem();
            if(currentItem instanceof Ingredient){
                Ingredient ingredient = (Ingredient) currentItem;
                if(ingredient.getIngredientState() == IngredientState.RAW){
                    plate.setClean(false);
                    Dish dish = new Dish("Dish");
                    dish.addComponenet(ingredient);
                    this.storedItem = dish;
                    chef.setCurrentItem(null);
                }
            }
        }
    }

    public void plateFromUtensil(Chef chef){
        if(storedItem instanceof OBJ_Plate){
            OBJ_Plate plate = (OBJ_Plate) storedItem;
            if(!plate.isClean()){
                return;
            }
        
            Item currentItem = chef.getCurrentItem();
            if(currentItem instanceof KitchenUtensil){
                KitchenUtensil utensil = (KitchenUtensil) currentItem;

                if(utensil.getContents().isEmpty()){
                    return;
                }

                Ingredient ingredient = utensil.getContents().iterator().next();    //ambil inrgedient pertama
                if(ingredient.getIngredientState() == IngredientState.COOKED){
                    plate.setClean(false);
                    Dish dish = new Dish("Dish");
                    dish.addComponenet(ingredient);
                    this.storedItem = dish;
                    utensil.clearContents();
                }
            }
        }
    }

    @Override
    public void interact(Chef chef){
        Item currentItem = chef.getCurrentItem();

        if (currentItem == null) {
            if (storedItem != null) {
                chef.setCurrentItem(storedItem);
                storedItem = null;
            }
            return;
        }

        if(currentItem instanceof OBJ_Plate){
            OBJ_Plate plate = (OBJ_Plate) currentItem;
            placePlate(chef, plate);
        } else if(currentItem instanceof Ingredient){
            plateDish(chef);
        } else if(currentItem instanceof KitchenUtensil){
            plateFromUtensil(chef);
        }
    }
}

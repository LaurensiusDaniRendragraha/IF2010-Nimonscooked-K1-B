// package object.stations;

// import entity.chef.Chef;
// import object.items.Item;
// import object.items.ingredients.Ingredient;

// public class OBJ_IngredientStorage extends Station{
//     private Ingredient storedIngredient;
//     private Item topItem;

//     public OBJ_IngredientStorage(Ingredient ingredient){
//         super("Ingredient Storage");
//         this.storedIngredient = ingredient;
//         this.topItem = null;
//     }

//     public void storeItem(Item item){
//         this.topItem = item;
//     }

//     public Ingredient takeIngredient(){
//         if(storedIngredient == null){
//             return null;
//         }
//         return storedIngredient;
//     }

//     @Override
//     public void interact(Chef chef){
//         Item currentItem = chef.getCurrentItem();

//         if(currentItem != null){
//             storeItem(currentItem);
//             chef.setCurrentItem(null);
//         } else{
//             if(topItem != null){
//                 topItem = null;
//                 chef.setCurrentItem(topItem);
//             } else{
//                 Ingredient ingredient = takeIngredient();
//                 if(ingredient != null){
//                     chef.setCurrentItem(ingredient);
//                 }
//             }
//         }
//     }
// }

package object.stations;

import java.io.IOException;

import javax.imageio.ImageIO;

import object.items.ingredients.Ingredient;
import object.items.ingredients.OBJ_Bun;
import object.items.ingredients.OBJ_Cheese;
import object.items.ingredients.OBJ_Lettuce;
import object.items.ingredients.OBJ_Meat;
import object.items.ingredients.OBJ_Tomato;

public class OBJ_IngredientStorage extends Station {

    private Ingredient storedIngredient;

    public OBJ_IngredientStorage(Ingredient ingredient) {
        // Nama station jadi spesifik, misal "Meat Storage"
        super(ingredient.getName() + " Storage"); 
        this.storedIngredient = ingredient;
        
        // LOGIC LOAD GAMBAR DINAMIS
        // Akan mencari file: storage_meat.png, storage_bun.png, dst.
        String imageName = "storage_" + ingredient.getName().toLowerCase();
        String path = "/asset/stationsAsset/ingredientStorage" + imageName + ".png";

        try {
            super.image = ImageIO.read(getClass().getResourceAsStream(path));
        } catch (IOException e) {
            System.out.println("Error loading storage image: " + path);
            e.printStackTrace();
            // Fallback ke gambar default jika gambar spesifik tidak ditemukan
            try {
                super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/ingredient_storage.png"));
            } catch (IOException ex) { ex.printStackTrace(); }
        }
    }

    public Ingredient getIngredient(){
        if(storedIngredient == null){
            return null;
        }
        
        String name = storedIngredient.getName();
        
        switch (name) {
            case "Bun": return new OBJ_Bun();
            case "Meat": return new OBJ_Meat();
            case "Cheese": return new OBJ_Cheese();
            case "Lettuce": return new OBJ_Lettuce();
            case "Tomato": return new OBJ_Tomato();
            default: return null;
        }
    }

}
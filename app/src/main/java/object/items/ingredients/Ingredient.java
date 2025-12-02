package object.items.ingredients;

import java.io.IOException;

import javax.imageio.ImageIO;

import object.items.Item;

public abstract class Ingredient extends Item {
    private IngredientState state;

    public Ingredient(String name, IngredientState state) {
        super(name);
        this.state = state;
        updateImage(); // Load gambar awal saat object dibuat
    }

    public IngredientState getIngredientState() {
        return this.state;
    }

    public void setIngredientState(IngredientState state) {
        this.state = state;
        updateImage(); // Ganti gambar otomatis saat state berubah
    }

    public void updateImage() {
        String imageName = name.toLowerCase() + "_" + state.toString().toLowerCase();
        String path = "/asset/ingredientAsset/" + imageName + ".png";

        try {
            // Contoh path: /asset/ingredients/meat_cooked.png
            image = ImageIO.read(getClass().getResourceAsStream(path));
        } catch (IOException e) {
            // Fallback jika gambar tidak ditemukan (misal lettuce_cooked ga ada)
            System.out.println("Image not found: " + path);
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            // Handle jika path null
             System.out.println("Image path invalid: " + path);
        }
    }
}
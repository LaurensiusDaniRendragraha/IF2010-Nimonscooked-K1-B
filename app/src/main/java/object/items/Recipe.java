package object.items;

import java.util.ArrayList;
import java.util.List;

import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;

public class Recipe {
    private String name;
    private List<String> requiredIngredientNames;
    private List<IngredientState> requiredIngredientStates;

    public Recipe(String name) {
        this.name = name;
        this.requiredIngredientNames = new ArrayList<>();
        this.requiredIngredientStates = new ArrayList<>();
    }

    public void addIngredient(String ingredientName, IngredientState ingredientState) {
        requiredIngredientNames.add(ingredientName);
        requiredIngredientStates.add(ingredientState);
    }

    public String getName() {
        return this.name;
    }

    // Method untuk mengecek apakah Dish sesuai dengan Resep ini 
    // (nanti untuk pengecekan sesuai resep atau engga, method ini dipanggil di serving station)
    // Kenapa methodnya disini? krn serving station menggunakan recipe sebagai pedoman, sehingga
    // gw mikir method matches lebi cocok ditaro di recipe
    public boolean matches(Dish dish) {
        List<Ingredient> dishIngredients = dish.getComponents();

        // 1. Cek jumlah bahan. Jika beda, pasti salah.
        if (dishIngredients.size() != this.requiredIngredientNames.size()) {
            return false;
        }

        // 2. Cek kelengkapan bahan
        // Kita harus pastikan setiap bahan di resep ADA di piring dengan STATE yang benar
        // *note: logicnya masih simple (asumsi urutan tidak penting)
        int matchCount = 0;
        
        for (int i = 0; i < this.requiredIngredientNames.size(); i++) {
            String reqName = this.requiredIngredientNames.get(i);
            IngredientState reqState = this.requiredIngredientStates.get(i);
            
            boolean found = false;
            for (Ingredient ing : dishIngredients) {
                // Cek Nama DAN Cek State (COOKED/RAW/CHOPPED)
                if (ing.getName().equals(reqName) && ing.getIngredientState() == reqState) {
                    found = true;
                    break;
                }
            }
            
            if (found) {
                matchCount++;
            }
        }

        return matchCount == this.requiredIngredientNames.size(); //return true kalo sesuai
    }
}
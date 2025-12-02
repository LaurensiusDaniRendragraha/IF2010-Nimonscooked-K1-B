package object.items;

import java.util.ArrayList;
import java.util.List;

import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;
import object.items.kitchen_utensils.OBJ_Plate;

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

    public List<String> getRequiredIngredientNames() {
        return this.requiredIngredientNames;
    }

    // Method untuk mengecek apakah Dish sesuai dengan Resep ini 
    // (nanti untuk pengecekan sesuai resep atau engga, method ini dipanggil di serving station)
    // Kenapa methodnya disini? krn serving station menggunakan recipe sebagai pedoman, sehingga
    // gw mikir method matches lebi cocok ditaro di recipe
    public boolean matches(OBJ_Plate plate) {
        List<Ingredient> plateIngredients = plate.getContents(); // Ambil isi piring

        // 1. Cek Jumlah Bahan
        // Kalau jumlahnya beda, pasti salah (misal: Resep 3 bahan, Piring isi 2 bahan -> Salah)
        if (plateIngredients.size() != requiredIngredientNames.size()) {
            return false;
        }

        // 2. Buat salinan list bahan di piring untuk dicek (agar bisa dicoret/remove saat ketemu)
        // Kita butuh copy agar list asli di piring tidak hilang
        List<Ingredient> tempPlateIngredients = new ArrayList<>(plateIngredients);

        // 3. Cek setiap bahan yang dibutuhkan Resep
        for (int i = 0; i < requiredIngredientNames.size(); i++) {
            String reqName = requiredIngredientNames.get(i);
            IngredientState reqState = requiredIngredientStates.get(i);
            
            boolean found = false;
            
            // Cari bahan yang cocok di piring
            for (int j = 0; j < tempPlateIngredients.size(); j++) {
                Ingredient ing = tempPlateIngredients.get(j);
                
                if (ing.getName().equals(reqName) && ing.getIngredientState() == reqState) {
                    found = true;
                    tempPlateIngredients.remove(j); // HAPUS dari list sementara agar tidak terhitung 2x
                    break; // Lanjut ke bahan resep berikutnya
                }
            }
            
            // Jika ada 1 saja bahan resep yang tidak ketemu di piring -> Gagal
            if (!found) {
                return false;
            }
        }

        // Jika semua loop selesai dan found selalu true -> Cocok
        return true;
    }
}
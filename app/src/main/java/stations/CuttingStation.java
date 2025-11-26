package stations;

import entity.Chef;
import items.Item;
import items.Ingredient;

public class CuttingStation extends Station {
    private Item storedItem; // Barang yang ditaruh di talenan

    @Override
    public void interact(Chef chef) {
        Item handItem = chef.getHeldItem();

        // 1. Taruh item ke talenan (Drop)
        if (storedItem == null && handItem != null) {
            storedItem = handItem;
            chef.setHeldItem(null);
        }
        // 2. Ambil item dari talenan (Pick Up)
        else if (storedItem != null && handItem == null) {
            // Harusnya tidak bisa diambil kalau sedang dipotong (Busy)
            chef.setHeldItem(storedItem);
            storedItem = null;
        }
        // 3. Aksi Potong (Interact saat item ada di talenan)
        else if (storedItem != null) {
            // Panggil method private untuk logika thread
            startCuttingProcess(chef);
        }
    }

    private void startCuttingProcess(Chef chef) {
        // Pastikan storedItem adalah Ingredient mentah
        if (storedItem instanceof Ingredient) {
            Ingredient ing = (Ingredient) storedItem;
            
            // Implementasi Thread untuk durasi 3 detik
            new Thread(() -> {
                chef.setBusy(true); // Chef diam
                try {
                    System.out.println("Sedang memotong...");
                    Thread.sleep(3000); // 3000ms = 3 detik
                    
                    ing.chop(); // Panggil method chop di Ingredient
                    System.out.println("Selesai memotong!");
                    
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    chef.setBusy(false); // Chef bebas gerak lagi
                }
            }).start();
        }
    }
}
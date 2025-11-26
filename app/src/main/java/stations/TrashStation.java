package stations;

import entity.Chef;
import items.Item;
import items.KitchenUtensil;

public class TrashStation extends Station {
    @Override
    public void interact(Chef chef) {
        Item item = chef.getHeldItem();

        // Logic Trash: Buang item
        if (item != null) {
            // Jika Utensil (Panci/Piring), buang isinya saja
            if (item instanceof KitchenUtensil) {
                ((KitchenUtensil) item).clearContents();
                System.out.println("Isi utensil dibuang.");
            } else {
                // Jika ingredient/dish, buang itemnya dari tangan
                chef.setHeldItem(null);
                System.out.println("Item dibuang ke sampah.");
            }
        }
    }
}

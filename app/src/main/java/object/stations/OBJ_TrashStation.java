// package object.stations;

// import entity.chef.Chef;
// import object.items.Item;
// import object.items.ingredients.Ingredient;
// import object.items.kitchen_utensils.KitchenUtensil;

// public class OBJ_TrashStation extends Station {
//     public OBJ_TrashStation() {
//         super("Trash Station");
//     }

//     @Override
//     public void interact(Chef chef) {
//         Item currentItem = chef.getCurrentItem();

//         if(currentItem == null){
//             return;
//         }

//         if(currentItem instanceof KitchenUtensil){
//             KitchenUtensil utensil = (KitchenUtensil) currentItem;
//             utensil.clearContents();
//         } else if(currentItem instanceof Ingredient){
//             chef.setCurrentItem(null);
//         }
//     }
// }

package object.stations;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class OBJ_TrashStation extends Station {

    private BufferedImage imageClosed;
    private BufferedImage imageOpen;
    
    private int openTimer = 0; // Timer untuk animasi tutup terbuka
    
    public OBJ_TrashStation() {
        super("Trash Station");
        try {
            // Load 2 Gambar
            this.imageClosed = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/trashStation/trash_station_closed.png"));
            this.imageOpen = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/trashStation/trash_station_open.png"));
            
            // Set Default
            this.image = imageClosed;
        } catch (IOException e) { e.printStackTrace(); }
    }

    // Method ini dipanggil oleh TrashAction
    public void openLid() {
        this.image = imageOpen;
        this.openTimer = 30; // Buka selama 30 frame (0.5 detik di 60FPS)
    }

    @Override
    public void update() {
        // Logic Timer Animasi
        if (openTimer > 0) {
            openTimer--;
            
            // Jika waktu habis, tutup kembali
            if (openTimer == 0) {
                this.image = imageClosed;
            }
        }
    }
    
}
// package object.stations;

// import java.util.List;
// import java.util.ArrayList;

// import object.items.Dish;
// import object.items.kitchen_utensils.OBJ_Plate;
// import order.Order;
// import entity.chef.Chef;
// import main.OrderManager;
// import object.items.Item;

// public class OBJ_ServingCounter extends Station {
//     private OrderManager orderManager;
//     private OBJ_PlateStorage plateStorage;
//     private int score;

//     public OBJ_ServingCounter(OBJ_PlateStorage plateStorage, OrderManager orderManager) {
//         super("Serving Counter");
//         this.orderManager = orderManager;
//         this.plateStorage = plateStorage;
//         this.score = 0;
//     }

//     public void serveDish(Dish dish, OBJ_Plate plate){
//         if(dish == null){       //kl dikasih plate kosongan (bukan dish)
//             return;
//         }

//         boolean matched = orderManager.checkDish(dish);
//         if(matched){
//             plate.setClean(false);
//         } else{
//             plate.setClean(false);
//         }

//         new Thread(() ->{
//             try {
//                 Thread.sleep(10000);
//                 plateStorage.addPlate(plate);
//             } catch (InterruptedException e) {
//                 e.printStackTrace();
//             }
//         }).start();
//     }

//     @Override
//     public void interact(Chef chef){
//         Item currentItem = chef.getCurrentItem();

//         if(currentItem instanceof OBJ_Plate){
//             OBJ_Plate plate = (OBJ_Plate) currentItem;
//             Dish currentDish = null;

//             if(currentItem instanceof Dish){
//                 currentDish = (Dish) currentItem;
//             }

//             if(currentDish != null){
//                 serveDish(currentDish, plate);
//             }
//         }
//     }

//     public int getScore(){
//         return score;
//     }
// }

package object.stations;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import object.items.kitchen_utensils.OBJ_Plate;
import java.io.IOException;
import javax.imageio.ImageIO;

import main.GamePanel;

public class OBJ_ServingCounter extends Station {
    
    // List untuk menampung piring yang sedang "pending" kembali ke storage
    private List<PendingPlate> pendingPlates = new ArrayList<>();
    private OBJ_PlateStorage plateStorageLink; // Referensi ke Plate Storage

    public OBJ_ServingCounter(OBJ_PlateStorage storage) {
        super("Serving Counter");
        this.plateStorageLink = storage;
        try {
            super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/servingCounter/serving_counter3.png"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void addPendingPlate(OBJ_Plate plate) {
        plate.setClean(false); // Jadi kotor
        plate.clearContents(); // Makanan hilang (dimakan)
        // Tambahkan ke list dengan timer 10 detik (600 frames)
        pendingPlates.add(new PendingPlate(plate, 600)); 
    }

    @Override
    public void update() {
        // Loop mundur agar aman saat remove
        for (int i = pendingPlates.size() - 1; i >= 0; i--) {
            PendingPlate pp = pendingPlates.get(i);
            pp.timer--;
            if (pp.timer <= 0) {
                // ANIMASI LOGIC: Hilang dari sini -> Muncul di Plate Storage
                if (plateStorageLink != null) {
                    plateStorageLink.returnDirtyPlate(pp.plate);
                    System.out.println("Plate returned to storage (Dirty)");
                }
                pendingPlates.remove(i);
            }
        }
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        // 1. Gambar Meja Counter
        super.draw(g2, gp);

        // 2. Gambar Tumpukan Piring Pending (Dirty)
        if (!pendingPlates.isEmpty()) {
            int yOffset = 0;
            
            // Kita gambar tumpukan piring kotor yang sedang menunggu
            for (PendingPlate pp : pendingPlates) {
                pp.plate.screenX = this.screenX;
                pp.plate.screenY = this.screenY - yOffset;
                
                // Gambar piring kotor
                pp.plate.draw(g2, gp);
                
                yOffset += 5; // Geser ke atas
            }

            // 3. Gambar Timer Bar (Indikator kapan piring paling bawah akan pergi)
            // Ambil piring yang paling tua (index 0)
            PendingPlate oldest = pendingPlates.get(0);
            double progress = (double) oldest.timer / 600.0; // 0.0 to 1.0
            int barWidth = (int) (progress * gp.tileSize);

            g2.setColor(Color.RED);
            g2.fillRect(screenX, screenY - 10, barWidth, 4);
            g2.setColor(Color.BLACK);
            g2.drawRect(screenX, screenY - 10, gp.tileSize, 4);
        }
    }

    // Helper Class
    private class PendingPlate {
        OBJ_Plate plate;
        int timer;
        public PendingPlate(OBJ_Plate p, int t) { this.plate = p; this.timer = t; }
    }
}
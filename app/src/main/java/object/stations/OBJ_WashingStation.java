// package object.stations;

// import java.util.Queue;
// import java.util.LinkedList;

// import object.items.kitchen_utensils.OBJ_Plate;
// import entity.chef.Chef;
// import object.items.Item;

// public class OBJ_WashingStation extends Station {
//     private Queue<OBJ_Plate> dirtyPlates;
//     private Queue<OBJ_Plate> cleanPlates;
//     private boolean inProgress;
//     private long washingStartTime;

//     public OBJ_WashingStation() {
//         super("Washing Station");
//         this.dirtyPlates = new LinkedList<>();
//         this.cleanPlates = new LinkedList<>();
//         this.inProgress = false;
//         this.washingStartTime = 0;
//     }

//     public void addDirtyPlates(OBJ_Plate plate) {
//         if(plate.isClean()){
//             return;
//         }
//         dirtyPlates.add(plate);
//     }

//     public void startWashing() {
//         if(dirtyPlates.isEmpty() || inProgress){
//             return;
//         }

//         inProgress = true;
//         OBJ_Plate plate = dirtyPlates.poll();
//         washingStartTime = System.currentTimeMillis();

//         new Thread(new Runnable() {
//             @Override
//             public void run() {
//                 try {
//                     Thread.sleep(3000);
//                     plate.setClean(true);
//                     cleanPlates.add(plate);
//                 } catch (InterruptedException e) {
//                     e.printStackTrace();
//                 } finally{
//                     inProgress = false;
//                 }
//             }
//         }).start();
//     }

//     public void checkWashingStatus() {
//         if(!inProgress) {
//             return;
//         }

//         long currentTime = System.currentTimeMillis();
//         long washTime = currentTime - washingStartTime;

//         if(washTime >= 3000) {
//             OBJ_Plate plate = dirtyPlates.peek();
//             plate.setClean(true);
//             cleanPlates.add(plate);
//             inProgress = false;
//         }
//     }

//     public void stopWashing() {
//         if(inProgress) {
//             inProgress = false;
//         }
//     }

//     public void resumeWashing() {
//         if(!dirtyPlates.isEmpty() && !inProgress){
//             startWashing();
//         }
//     }

//     @Override
//     public void interact(Chef chef){
//         Item currentItem = chef.getCurrentItem();

//         if(currentItem instanceof OBJ_Plate){
//             OBJ_Plate plate = (OBJ_Plate) currentItem;
//             addDirtyPlates(plate);
//         }
//     }
// }

package object.stations;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Stack;
import java.io.IOException;
import javax.imageio.ImageIO;

import main.GamePanel;
import object.items.kitchen_utensils.OBJ_Plate;

public class OBJ_WashingStation extends Station {
    
    // Stack untuk piring kotor
    public Stack<OBJ_Plate> dirtyPlates = new Stack<>();

    // Link ke Station Output (Tile sebelahnya)
    public OBJ_WashingStation_Output outputStation; 
    
    // Progress disimpan di sini agar tidak hilang saat pause
    public double washProgress = 0;

    // Kita pakai Thread.sleep(100) -> 10 tick per detik.
    // Butuh 3 detik = 30 tick.
    // 100% / 30 tick = 3.333... per tick.
    public final double WASH_STEP = 100.0 / 30.0; 

    public OBJ_WashingStation() {
        super("Washing Station");
        try {
            super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/washingStation/washing_station_dirty.png"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    // Method untuk menghubungkan tile output
    public void setOutputStation(OBJ_WashingStation_Output output) {
        this.outputStation = output;
    }

    public void addDirtyPlate(OBJ_Plate plate) {
        if (!plate.isClean()) {
            dirtyPlates.push(plate);
        }
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        // 1. Gambar Station (Wastafel)
        super.draw(g2, gp);

        // 2. Gambar Tumpukan Piring Kotor
        // Kita loop stack-nya untuk menggambar piring satu per satu menumpuk ke atas
        if (!dirtyPlates.isEmpty()) {
            int yOffset = 0;
            // Loop for-each di Stack Java iterasi dari elemen pertama (bawah) ke terakhir (atas)
            for (OBJ_Plate p : dirtyPlates) {
                // Set posisi sementara piring ke posisi station
                p.screenX = this.screenX;
                // Geser ke atas sedikit (-4 pixel) tiap piring
                p.screenY = this.screenY - yOffset; 
                
                // Gambar piringnya
                p.draw(g2, gp);
                
                yOffset += 4; // Offset untuk piring berikutnya
            }
        }

        // 3. Gambar Progress Bar & Animasi Cuci
        if (washProgress > 0) {
            
            // A. Progress Bar (Warna Biru Air)
            int barWidth = (int) (Math.min(washProgress, 100.0) / 100.0 * gp.tileSize);
            
            g2.setColor(Color.BLACK);
            g2.fillRect(screenX, screenY - 15, gp.tileSize, 5);
            
            g2.setColor(new Color(0, 191, 255)); // Deep Sky Blue
            g2.fillRect(screenX, screenY - 15, barWidth, 5);

            // B. Animasi Gelembung (Bubbles) - Visual Feedback
            // Menggambar lingkaran putih/biru kecil yang muncul acak saat mencuci
            long time = System.currentTimeMillis();
            if (time % 200 < 100) { // Kedip-kedip setiap 0.2 detik
                g2.setColor(Color.WHITE);
                g2.fillOval(screenX + 10, screenY + 10, 8, 8);
                g2.fillOval(screenX + 30, screenY + 20, 5, 5);
                g2.fillOval(screenX + 20, screenY + 30, 6, 6);
            }
        }
    }
}
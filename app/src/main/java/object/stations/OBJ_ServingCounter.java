package object.stations;

import java.awt.Color;
import java.awt.Graphics2D;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.imageio.ImageIO;

import main.Main;
import main.GamePanel;
// import main.Logger;
import object.items.kitchen_utensils.OBJ_Plate;
import order.Order;

public class OBJ_ServingCounter extends Station {
    
    // Gunakan Thread-Safe List karena akan diakses oleh Main Thread (Draw) dan Worker Thread (Remove)
    private CopyOnWriteArrayList<PendingPlate> pendingPlates = new CopyOnWriteArrayList<>();
    private OBJ_PlateStorage plateStorageLink; 

    public OBJ_ServingCounter(OBJ_PlateStorage storage) {
        super("Serving Counter");
        this.plateStorageLink = storage;
        try {
            super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/servingCounter/serving_counter3.png"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    // Method ini dipanggil oleh ServingAction
    public void servePlate(OBJ_Plate plate, Order matchedOrder) {
        
        long duration = 10000; 
        PendingPlate pp = new PendingPlate(plate, matchedOrder, System.currentTimeMillis(), duration);
        pendingPlates.add(pp);

        new Thread(() -> {
            try {
                Thread.sleep(duration); 
            } catch (InterruptedException e) { e.printStackTrace(); }

            if (!pendingPlates.contains(pp)) return; 
            
            if (pp.order != null) {
                // SUKSES
                // Ubah 'main.Main.gp' menjadi 'Main.gp' karena sudah di-import
                Main.gp.orderManager.finalizeOrder(pp.order, true);
            } else {
                // GAGAL
                Main.gp.orderManager.finalizeOrder(null, false);
            }

            plate.clearContents(); 
            plate.setClean(false); 
            
            if (plateStorageLink != null) {
                plateStorageLink.returnDirtyPlate(plate);
            }
            pendingPlates.remove(pp);

        }, "Serving-Timer-Thread").start();
    }

    public void reset() {
        // Membersihkan list. 
        // Efeknya: Thread yang sedang tidur (sleep), pas bangun nanti akan ngecek list ini.
        // Karena piringnya sudah dihapus dari list, thread tersebut akan batal mengembalikan piring ke storage.
        pendingPlates.clear(); 
    }

    @Override
    public void update() {
        // Kosong! Logic timer sudah pindah ke Thread.
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        super.draw(g2, gp);

        // Gambar Piring yang sedang menunggu
        if (!pendingPlates.isEmpty()) {
            int yOffset = 0;
            long currentTime = System.currentTimeMillis();

            for (PendingPlate pp : pendingPlates) {
                pp.plate.screenX = this.screenX;
                pp.plate.screenY = this.screenY - yOffset;
                
                pp.plate.draw(g2, gp);
                
                // --- GAMBAR PROGRESS BAR KECIL ---
                // Hitung sisa waktu berdasarkan System Time
                long elapsed = currentTime - pp.startTime;
                double progress = (double) elapsed / pp.duration;
                
                if (progress < 1.0) {
                    int barWidth = (int) (progress * gp.tileSize);
                    g2.setColor(Color.RED); // Merah = Menunggu
                    g2.fillRect(screenX, screenY - yOffset - 5, barWidth, 4);
                }

                yOffset += 5; 
            }
        }
    }

    // Helper Class untuk Visualisasi
    private class PendingPlate {
        OBJ_Plate plate;
        Order order;
        long startTime;
        long duration;

        public PendingPlate(OBJ_Plate p, Order o, long start, long dur) { 
            this.plate = p; 
            this.order = o;
            this.startTime = start;
            this.duration = dur;
        }
    }
}
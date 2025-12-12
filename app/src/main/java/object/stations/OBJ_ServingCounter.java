package object.stations;

import java.awt.Color;
import java.awt.Graphics2D;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.imageio.ImageIO;

import main.GamePanel;
import main.Logger;
import object.items.kitchen_utensils.OBJ_Plate;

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
    public void servePlate(OBJ_Plate plate) {
        
        // 2. Buat Wrapper untuk visualisasi progress bar
        long duration = 10000; // 10 Detik
        PendingPlate pp = new PendingPlate(plate, System.currentTimeMillis(), duration);
        pendingPlates.add(pp);

        // 3. --- CONCURRENCY: START THREAD ---
        new Thread(() -> {
            Logger.log("Plate served. Waiting 10s to return...");
            
            try {
                Thread.sleep(duration); // Tidur 10 detik
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // Jika pp sudah tidak ada di list (karena di-reset), batalkan aksi
            if (!pendingPlates.contains(pp)) {
                return; 
            }

            // 4. Setelah 10 Detik:

            plate.clearContents(); 
            
            // Ubah jadi kotor
            plate.setClean(false); 
            
            // Kembalikan ke Storage
            if (plateStorageLink != null) {
                plateStorageLink.returnDirtyPlate(plate);
                Logger.log("Plate returned to storage (Dirty).");
            }

            // Hapus dari visual Serving Counter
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
        long startTime;
        long duration;

        public PendingPlate(OBJ_Plate p, long start, long dur) { 
            this.plate = p; 
            this.startTime = start;
            this.duration = dur;
        }
    }
}
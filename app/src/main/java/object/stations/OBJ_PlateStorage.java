// package object.stations;

// import java.util.Stack;

// import object.items.kitchen_utensils.OBJ_Plate;
// import entity.chef.Chef;

// public class OBJ_PlateStorage extends Station {
//     private Stack<OBJ_Plate> stack;

//     public OBJ_PlateStorage() {
//         super("Plate Storage");
//         this.stack = new Stack<>();
//         initializePlates(4);
//     }

//     public void initializePlates(int numPlates) {
//         for(int i = 0; i < numPlates; i++){
//             stack.push(new OBJ_Plate());
//         }
//     }

//     public OBJ_Plate takePlate() {          //logikanya dia ga peduli ga sih ktoro ato bersih
//         if(stack.isEmpty()){                //intinya ambil plate di stack paling atas
//             return null;
//         }
//         return stack.pop();
//     }

//     public void addPlate(OBJ_Plate dirtyPlate) {    //LIFO kl ada piring kotor taro paling atas
//         stack.push(dirtyPlate);
//     }

//     @Override
//     public void interact(Chef chef){
//         OBJ_Plate plate = takePlate();
//         if(plate != null){
//             chef.setCurrentItem(plate);
//         }
//     }
// }

package object.stations;

import java.util.Stack;
import object.items.kitchen_utensils.OBJ_Plate;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
// import entity.chef.Chef;
import java.io.IOException;
import javax.imageio.ImageIO;

import main.GamePanel;

public class OBJ_PlateStorage extends Station {
    
    private Stack<OBJ_Plate> stack;

    public OBJ_PlateStorage() {
        super("Plate Storage");
        this.stack = new Stack<>();
        initializePlates(4); // Maks 4 piring awal
        
        try {
            super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/plateStorage/plate_storage.png"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void initializePlates(int numPlates) {
        for(int i = 0; i < numPlates; i++){
            OBJ_Plate p = new OBJ_Plate();
            p.setClean(true); // Awal game semua bersih
            stack.push(p);
        }
    }

    // Method untuk mengambil piring (LIFO)
    // "Piring hanya bisa diambil 1 per 1"
    public OBJ_Plate takePlate() {          
        if(stack.isEmpty()){                
            return null;
        }

        // Ambil yang paling atas (bisa bersih, bisa kotor)
        // Cek aturan: "Piring bersih dapat diambil apabila tidak ada piring kotor di atas"
        // Karena ini Stack, kita cuma bisa ambil yang paling atas.
        // Jadi logic ini otomatis terpenuhi. Kalau atasnya kotor, ya keambil kotor.
        return stack.pop();
    }

    // Method ini dipanggil oleh ServingCounter setelah 10 detik
    // Sesuai notes: "Piring kotor... dikirim ke bagian paling atas stack"
    public void returnDirtyPlate(OBJ_Plate dirtyPlate) {
        if (stack.contains(dirtyPlate)) {
            System.out.println("Glitch Prevented: Duplicate plate rejected from storage.");
            return;
        }
        
        dirtyPlate.setClean(false); // Pastikan statusnya kotor
        stack.push(dirtyPlate);
    }

    // Visualisasi Jumlah Piring
    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        // 1. Gambar Box Storage
        super.draw(g2, gp);
        
        // 2. Gambar Tumpukan Piring (Visual Stack)
        if (!stack.isEmpty()) {
            int yOffset = 0;
            
            // Loop stack untuk menggambar piring menumpuk
            for (OBJ_Plate p : stack) {
                p.screenX = this.screenX;
                // Geser ke atas sedikit (-3 pixel) agar terlihat padat
                p.screenY = this.screenY - yOffset; 
                
                p.draw(g2, gp); // Piring akan menggambar dirinya (bersih/kotor)
                
                yOffset += 3; 
            }

            // 3. Indikator Status Piring Paling Atas
            OBJ_Plate top = stack.peek();
            if (!top.isClean()) {
                // Jika paling atas kotor, kasih tanda silang merah atau teks
                g2.setColor(Color.RED);
                g2.setFont(new Font("Arial", Font.BOLD, 10));
                g2.drawString("DIRTY", screenX + 5, screenY - 5);
            }
        } else {
            // Jika kosong
            g2.setColor(Color.RED);
            g2.setFont(new Font("Arial", Font.BOLD, 10));
            g2.drawString("EMPTY", screenX + 6, screenY + 27);
        }
    }
}
package object.stations;

import java.awt.Graphics2D;
import java.io.IOException;
import java.util.Stack;
import javax.imageio.ImageIO;

import main.GamePanel;
import object.items.kitchen_utensils.OBJ_Plate;

public class OBJ_WashingStation_Output extends Station {
    
    // Stack khusus piring bersih
    public Stack<OBJ_Plate> cleanPlates = new Stack<>();

    public OBJ_WashingStation_Output() {
        super("Washing Output");
        try {
            // Gunakan gambar rak piring atau visual yang beda
            super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/washingStation/washing_station_clean.png")); 
        } catch (IOException e) { e.printStackTrace(); }
        
        this.collision = true;
    }

    public void addCleanPlate(OBJ_Plate plate) {
        if (cleanPlates.contains(plate)) {
            System.out.println("Glitch Prevented: Duplicate clean plate rejected.");
            return;
        }
        
        plate.setClean(true);
        cleanPlates.push(plate);
    }

    public OBJ_Plate takeCleanPlate() {
        if (!cleanPlates.isEmpty()) {
            return cleanPlates.pop();
        }
        return null;
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp) {
        // 1. Gambar Rak Piring
        super.draw(g2, gp);

        // 2. Gambar Tumpukan Piring Bersih
        if (!cleanPlates.isEmpty()) {
            int yOffset = 0;
            for (OBJ_Plate p : cleanPlates) {
                p.screenX = this.screenX;
                p.screenY = this.screenY - yOffset;
                
                p.draw(g2, gp);
                
                yOffset += 4; 
            }
        }
    }
}
package object.stations;

import java.awt.Graphics2D;

import main.GamePanel;
import object.GameObject;
import object.items.Item; // Import Item specifically

public abstract class Station extends GameObject {
    
    // STRICT TYPING: Only 'Item' subclasses can be placed here.
    // You cannot place another Station on top of a Station.
    public Item itemOnTop = null; 

    public Station(String name) {
        super.name = name;
        super.collision = true; // Stations are solid by default
    }
    
    // Meskipun isinya kosong, ini menegaskan bahwa Station adalah entity yang BISA di-update.
    @Override
    public void update() {
        // Default: Tidak melakukan apa-apa.
        // Station statis (Counter, Storage) akan pakai method ini.
        // Station dinamis (Cooking, Trash, Serving) AKAN MENIMPA (OVERRIDE) method ini.
    }

    // Override draw untuk menggambar item di atas station
    @Override
    public void draw(Graphics2D g2, GamePanel gp){
        
        super.draw(g2, gp); 

        if (itemOnTop != null) {
            itemOnTop.screenX = this.screenX;
            itemOnTop.screenY = this.screenY;
            itemOnTop.draw(g2, gp);
        }

    }
}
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

    // Override draw untuk menggambar item di atas meja
    @Override
    public void draw(Graphics2D g2, GamePanel gp){
        // 1. Draw the Table (The Station itself)
        super.draw(g2, gp); 

        // 2. Draw the Item on Top
        if (itemOnTop != null) {
            // CRITICAL STEP: Snap the item's position to the station's position
            itemOnTop.screenX = this.screenX;
            itemOnTop.screenY = this.screenY;

            // Call the ITEM'S draw method.
            // This ensures that if it's a Plate, it draws the stack of burgers.
            // If it's a Pan, it draws the meat inside.
            itemOnTop.draw(g2, gp);
        }
    }
}
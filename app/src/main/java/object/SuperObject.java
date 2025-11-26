// ini harusnya kayak abstract class gitu untuk object yang menjadi
// fondasi utama untuk semua atribut yang haris dimiliki oleh
// tiap objeck

package object;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import main.GamePanel;

public class SuperObject {
    
    public BufferedImage image;
    public String name;
    public boolean collision = false;
    public int screenX, screenY;
    public Rectangle solidArea = new Rectangle(0, 0, 48, 48);
    public int solidAreaDefaultX = 0;
    public int solidAreaDefaultY = 0;
 
    public void draw(Graphics2D g2, GamePanel gp){
        
        g2.drawImage(this.image, this.screenX, this.screenY, gp.tileSize, gp.tileSize, null);
    }
}



/*
C (CuttingStation), A (AssemblyStation), 
R (CookingStation), S (ServingCounter), 
T (TrashStation)
P (PlateStorage), I (IngredientStorage), 


W(WasingStation???)

*/
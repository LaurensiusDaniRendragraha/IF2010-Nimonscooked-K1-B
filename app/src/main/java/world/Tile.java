// ini class basically untuk object tile aja sih,
// di dalemnya ada atribut image dari tile nya, dan 
// state collision nya (secara default di set false, jika
// mau ada collision, nanti di luar class ini ada yang nge set
// attribut collision menjadi true)

package world;

import java.awt.image.BufferedImage;

public class Tile {
    
    public BufferedImage image;
    public boolean collision = false;
}

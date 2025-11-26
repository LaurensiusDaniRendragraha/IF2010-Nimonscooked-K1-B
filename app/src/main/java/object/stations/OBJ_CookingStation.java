// ini class yang berisikan semua image Object Cooking Station.

package object.stations;

import java.io.IOException;

import javax.imageio.ImageIO;

import object.SuperObject;

public class OBJ_CookingStation extends SuperObject{
    
    public OBJ_CookingStation(int pilihan) {
        super.name = "Cooking Station";
        if (pilihan == 1) {
            try {
                super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/cooking_station1_1.png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        else if (pilihan == 2) {
            try {
                super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/cooking_station2_1.png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        super.collision = true;
    }
}

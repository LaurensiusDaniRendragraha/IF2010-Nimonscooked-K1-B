// ini class yang berisikan semua image Object Assembly Station.

package object.stations;

import java.io.IOException;

import javax.imageio.ImageIO;

import object.SuperObject;

public class OBJ_AssemblyStation extends SuperObject{
    
    public OBJ_AssemblyStation(int pilihan) {
        super.name = "Assembly Station";
        switch (pilihan) {
            case 1:
                // Assembly Station yang bisa diakses chef jika ia melihat ke atas
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station1.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 2:
                // corner Assembly Station yang tidak bisa dikases chef (sudut kiri atas)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station2.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 3:
                // corner Assembly Station yang tidak bisa diakses chef (sudut kanan atas)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station3.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 4:
                // corner Assembly Station yang tidak bisa diakses chef (sudut kiri bawah)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station4.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 5:
                // corner Assembly Station yang tidak bisa diakses chef (sudut kanan bawah)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station5.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 6:
                // corner Assembly Station yang bisa diakses chef jika ia melihat ke kiri
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station6.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 7:
                // corner Assembly Station yang tidak bisa diakses chef (sudut kanan bawah)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assembly_station7.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
        }

        super.collision = true;
    }
    
}

// ini class yang berisikan semua image Object Assembly Station.

package object.stations;

import java.io.IOException;

import javax.imageio.ImageIO;

public class OBJ_AssemblyStation extends Station {
    
    public OBJ_AssemblyStation(int pilihan) {
        super("Assembly Station");
        switch (pilihan) {
            case 1:
                // Assembly Station yang bisa diakses chef jika ia melihat ke atas
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assemblyStation/assembly_station1.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 2:
                // corner Assembly Station yang tidak bisa dikases chef (corner kiri atas)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assemblyStation/assembly_station2.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 3:
                // corner Assembly Station yang tidak bisa diakses chef (corner kanan atas)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assemblyStation/assembly_station3.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 4:
                // Assembly Station yang bisa diakses chef jika ia melihat ke kiri
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assemblyStation/assembly_station4.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 5:
                // Assembly Station yang bisa diakses chef jika ia melihat ke kanan
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assemblyStation/assembly_station5.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 6:
                // corner Assembly Station yang tidak bisa diakses chef (corner kiri bawah)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assemblyStation/assembly_station6.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 7:
                // corner Assembly Station yang tidak bisa diakses chef (corner kanan bawah)
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assemblyStation/assembly_station7.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 8:
                // Assembly Station yang bisa diakses chef jika ia melihat ke bawah
                try {
                    super.image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/assemblyStation/sassembly_station8.png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
        }

    }
    
}

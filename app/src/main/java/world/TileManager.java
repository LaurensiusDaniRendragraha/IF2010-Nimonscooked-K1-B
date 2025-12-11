// class untuk nge manage Tile aja sih dan nge manage map nya as a whole

package world;

import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import javax.imageio.ImageIO;

import main.GamePanel;

public class TileManager {
    GamePanel gp;
    public Tile[] tiles;
    public int mapTileNum[][];

    public TileManager(GamePanel gp) {
        
        this.gp = gp;

        //nge inisialisasi jumlah tiles nya berapa di awal;
        this.tiles = new Tile[10];

        // nge inisialisasi mapTileNum untuk besarnya menjadi maxScreenCol, yaitu 14 dan maxScreenRow, yaitu 10 
        // (sesuai spesifikasi dokumen)
        this.mapTileNum = new int[gp.maxScreenCol][gp.maxScreenRow];

        // nge set Tile[] tiles untuk tiap tiles nya apa aja di tiap index;
        getTileImage();

        // nge set isi dari mapTileNum[][] dari file burgerMap01.txt yang telah di proses method loadMap(String filePath)
        loadMap("/maps/burgerMap01.txt");
    }

    // Ini untuk nge set image apa saja yang ada di tiap index pada array Tile[] tiles;
    public void getTileImage() {

        try {
            
            this.tiles[0] = new Tile();
            this.tiles[0].image = ImageIO.read(getClass().getResourceAsStream("/asset/tileAsset/kitchen_tile4.png"));

            this.tiles[1] = new Tile();
            this.tiles[1].image = ImageIO.read(getClass().getResourceAsStream("/asset/wallAsset/kitchen_wall2.png"));
            this.tiles[1].collision = true;
            
            this.tiles[2] = new Tile();
            this.tiles[2].image = ImageIO.read(getClass().getResourceAsStream("/asset/wallAsset/all_black.png"));
            this.tiles[2].collision = true;

            this.tiles[3] = new Tile();
            this.tiles[3].image = ImageIO.read(getClass().getResourceAsStream("/asset/stationsAsset/testingStations.png"));
            this.tiles[3].collision = true;

            // this.tiles[3] = new Tile();
            // this.tiles[3].image = ImageIO.read(getClass().getResourceAsStream("/asset/tileAsset/station.png"));

            // this.tiles[4] = new Tile();
            // this.tiles[4].image = ImageIO.read(getClass().getResourceAsStream("/asset/tileAsset/station.png"));

            // this.tiles[5] = new Tile();
            // this.tiles[5].image = ImageIO.read(getClass().getResourceAsStream("/asset/tileAsset/station.png"));

            // this.tiles[6] = new Tile();
            // this.tiles[6].image = ImageIO.read(getClass().getResourceAsStream("/asset/tileAsset/station.png"));

            // this.tiles[7] = new Tile();
            // this.tiles[7].image = ImageIO.read(getClass().getResourceAsStream("/asset/tileAsset/station.png"));

            // this.tiles[8] = new Tile();
            // this.tiles[8].image = ImageIO.read(getClass().getResourceAsStream("/asset/tileAsset/station.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Function ni intinya ngambil dari burgerMap.txt dan diubah menjadi matrix dan dimasukkin ke mapTileNum[col][row]
    // Nanti elemen apapun yang ada di dalam mapTileNum[col][num], misal mapTileNum[0][0] = 1, nah angka 1 ini adalah index array untuk
    // mengakses array Tile[] tiles, dimana tiap index itu menunjukkan tile apa yang di draw() nanti di map kita, kalau dalam kasus ini, 
    // index di 1 pada array Tile[] tiles berisi image di /asset/wallAsset/kitchen_wall.png, jadi nanti pas di method draw()
    // si method draw() tinggal akses this.tiles[mapTileNum[0][0]] untuk meng draw wall ke map nantinya.
    public void loadMap(String filePath) {

        try {

            InputStream is = getClass().getResourceAsStream(filePath); // ngebuat object untuk nge store file .txt
            BufferedReader br = new BufferedReader(new InputStreamReader(is)); // ngebuat object untuk read isi dari file .txt

            int col = 0;
            int row = 0;

            while (col < gp.maxScreenCol && row < gp.maxScreenRow) {

                String line = br.readLine(); // ngebuat object untuk baca line di file .txt

                while (col < gp.maxScreenCol) {
                    
                    String numbers[] = line.split(" "); // nge split di " " di satu line pada file .txt
                    
                    int num = Integer.parseInt(numbers[col]);  // ngeubah dari string jadi integer untuk element2 di array numbers[]

                    mapTileNum[col][row] = num; // masukin ke array matrix

                    col++;
                }

                if (col == gp.maxScreenCol) {
                    col = 0;
                    row++;
                }
            }
        } catch (Exception e) {

        }
    }

    // method yang jika di panggil akan nge draw image ke screen kita nantinya
    public void draw (Graphics2D g2) {
        
        // g2.drawImage(this.tiles[0].image, 0, 0, gp.tileSize, gp.tileSize, null);
        // g2.drawImage(this.tiles[0].image, 48, 0, gp.tileSize, gp.tileSize, null);
        // g2.drawImage(this.tiles[0].image, 96, 0, gp.tileSize, gp.tileSize, null);

        int col = 0; // col ke berapa
        int row = 0; // row ke berapa
        int x = 0; // coordinate x nya mulai dari mana untuk gambarnya
        int y = 0; // coordinate y nya mulai dari mana untuk gambarnya

        while (col < gp.maxScreenCol && row < gp.maxScreenRow) {

            int tileNum = mapTileNum[col][row];

            /*
            this whats basically happening blud:
            drawImage(Image img, int x, int y, int width, int height, ImageObserver observer) : boolean
            */
            g2.drawImage(this.tiles[tileNum].image, x, y, gp.tileSize, gp.tileSize, null);
            col++;
            x += gp.tileSize;

            if (col == gp.maxScreenCol) {
                col = 0;
                x = 0;
                row++;
                y += gp.tileSize;
            }
        }
    }
}

// Class ini basically untuk nge set tiap object ke array obj[] yang ada di class gamePanel

package main;

// import object.OBJ_CookingStation2;
import object.stations.OBJ_AssemblyStation;
import object.stations.OBJ_CookingStation;

public class AssetManager {
    
    GamePanel gp;

    public AssetManager(GamePanel gp) {
        this.gp = gp;
    }

    public void setObject() {
        
        //CookingStationsFacingRight (Stove) x = 6; y = 3
        gp.obj[0] = new OBJ_CookingStation(1);
        gp.obj[0].screenX = 5 * gp.tileSize;
        gp.obj[0].screenY = 2 * gp.tileSize;

        //CookingStationsFacingLeft (Stove) x = 10; y = 3
        gp.obj[1] = new OBJ_CookingStation(2);
        gp.obj[1].screenX = 9 * gp.tileSize;
        gp.obj[1].screenY = 2 * gp.tileSize;

        // //CookingStationsFacingRight (Stove) x = 6; y = 6
        // gp.obj[2] = new OBJ_CookingStation1();
        // gp.obj[2].screenX = 5 * gp.tileSize;
        // gp.obj[2].screenY = 5 * gp.tileSize;

        // //CookingStationsFacingLeft (Stove) x = 10; y = 6
        // gp.obj[3] = new OBJ_CookingStation2();
        // gp.obj[3].screenX = 9 * gp.tileSize;
        // gp.obj[3].screenY = 5 * gp.tileSize;

        gp.obj[2] = new OBJ_AssemblyStation(2);
        gp.obj[2].screenX = 5 * gp.tileSize;
        gp.obj[2].screenY = 0 * gp.tileSize;

        gp.obj[3] = new OBJ_AssemblyStation(1);
        gp.obj[3].screenX = 6 * gp.tileSize;
        gp.obj[3].screenY = 0 * gp.tileSize;

        gp.obj[4] = new OBJ_AssemblyStation(1);
        gp.obj[4].screenX = 7 * gp.tileSize;
        gp.obj[4].screenY = 0 * gp.tileSize;

        gp.obj[5] = new OBJ_AssemblyStation(1);
        gp.obj[5].screenX = 8 * gp.tileSize;
        gp.obj[5].screenY = 0 * gp.tileSize;

        gp.obj[6] = new OBJ_AssemblyStation(3);
        gp.obj[6].screenX = 9 * gp.tileSize;
        gp.obj[6].screenY = 0 * gp.tileSize;

        gp.obj[7] = new OBJ_AssemblyStation(7);
        gp.obj[7].screenX = 9 * gp.tileSize;
        gp.obj[7].screenY = 1 * gp.tileSize;

        gp.obj[8] = new OBJ_AssemblyStation(6);
        gp.obj[8].screenX = 5 * gp.tileSize;
        gp.obj[8].screenY = 1 * gp.tileSize;
    }
}

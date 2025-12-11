// Class ini basically untuk nge set tiap object ke array obj[] yang ada di class gamePanel

package main;

import object.items.kitchen_utensils.OBJ_FryingPan;
import object.items.ingredients.OBJ_Bun;
import object.items.ingredients.OBJ_Cheese;
import object.items.ingredients.OBJ_Lettuce;
import object.items.ingredients.OBJ_Meat;
import object.items.ingredients.OBJ_Tomato;
import object.stations.OBJ_AssemblyStation;
import object.stations.OBJ_CookingStation;
import object.stations.OBJ_CuttingStation;
import object.stations.OBJ_IngredientStorage;
import object.stations.OBJ_PlateStorage;
import object.stations.OBJ_ServingCounter;
import object.stations.OBJ_TrashStation;
import object.stations.OBJ_WashingStation;
import object.stations.OBJ_WashingStation_Output;

public class AssetManager {
    
    GamePanel gp;

    public AssetManager(GamePanel gp) {
        this.gp = gp;
    }

    public void setObject() {
        
        // __________________COOKING STATION & FRYING PAN____________________

        //CookingStationsFacingRight (Stove) x = 5; y = 2
        // Chef need to be facing left Cooking Station
        gp.stations[0] = new OBJ_CookingStation();
        gp.stations[0].screenX = 5 * gp.tileSize;
        gp.stations[0].screenY = 2 * gp.tileSize;
        
        OBJ_FryingPan pan1 = new OBJ_FryingPan("right");
        pan1.screenX = gp.stations[0].screenX; // Set posisi awal visual
        pan1.screenY = gp.stations[0].screenY;
        gp.stations[0].itemOnTop = pan1;       // Taruh di atas kompor
        gp.utensils.add(pan1);
        
        // Chef need to be facing right Cooking Station
        //CookingStationsFacingLeft (Stove) x = 9; y = 2
        gp.stations[1] = new OBJ_CookingStation();
        gp.stations[1].screenX = 9 * gp.tileSize;
        gp.stations[1].screenY = 2 * gp.tileSize;
        
        // Setup Panci 2
        OBJ_FryingPan pan2 = new OBJ_FryingPan("left");
        pan2.screenX = gp.stations[1].screenX;
        pan2.screenY = gp.stations[1].screenY;
        gp.stations[1].itemOnTop = pan2;
        gp.utensils.add(pan2);

        // Chef need to be facing left Cooking Station
        //CookingStationsFacingLeft (Stove) x = 5; y = 5
        gp.stations[2] = new OBJ_CookingStation();
        gp.stations[2].screenX = 5 * gp.tileSize;
        gp.stations[2].screenY = 5 * gp.tileSize;
        
        // Setup Panci 3
        OBJ_FryingPan pan3 = new OBJ_FryingPan("right");
        pan3.screenX = gp.stations[2].screenX;
        pan3.screenY = gp.stations[2].screenY;
        gp.stations[2].itemOnTop = pan3;
        gp.utensils.add(pan3);

        // Chef need to be facing right to the Cooking Station
        //CookingStationsFacingRight (Stove) x = 9; y = 5
        gp.stations[3] = new OBJ_CookingStation();
        gp.stations[3].screenX = 9 * gp.tileSize;
        gp.stations[3].screenY = 5 * gp.tileSize;
        
        // Setup Panci 4
        OBJ_FryingPan pan4 = new OBJ_FryingPan("left");
        pan4.screenX = gp.stations[3].screenX;
        pan4.screenY = gp.stations[3].screenY;
        gp.stations[3].itemOnTop = pan4;
        gp.utensils.add(pan4);

        // __________________ASSEMBLY STATION____________________
        
        // unreachable to chef Assembly Station
        gp.stations[4] = new OBJ_AssemblyStation(6);
        gp.stations[4].screenX = 0 * gp.tileSize;
        gp.stations[4].screenY = 7 * gp.tileSize;

        // Chef need to be facing up Assembly Station
        // unreachable to chef Assembly Station
        gp.stations[5] = new OBJ_AssemblyStation(7);
        gp.stations[5].screenX = 3 * gp.tileSize;
        gp.stations[5].screenY = 7 * gp.tileSize;

        // Chef need to be facing right Assembly Station
        gp.stations[6] = new OBJ_AssemblyStation(5);
        gp.stations[6].screenX = 3 * gp.tileSize;
        gp.stations[6].screenY = 6 * gp.tileSize;
        
        // unreachable to chef Assembly Station
        gp.stations[7] = new OBJ_AssemblyStation(2);
        gp.stations[7].screenX = 5 * gp.tileSize;
        gp.stations[7].screenY = 0 * gp.tileSize;

        // Chef need to be facing up Assembly Station
        gp.stations[8] = new OBJ_AssemblyStation(3);
        gp.stations[8].screenX = 6 * gp.tileSize;
        gp.stations[8].screenY = 0 * gp.tileSize;

        // Chef need to be facing up Assembly Station
        gp.stations[9] = new OBJ_AssemblyStation(2);
        gp.stations[9].screenX = 8 * gp.tileSize;
        gp.stations[9].screenY = 0 * gp.tileSize;

        // unreachable to chef Assembly Station
        gp.stations[10] = new OBJ_AssemblyStation(3);
        gp.stations[10].screenX = 9 * gp.tileSize;
        gp.stations[10].screenY = 0 * gp.tileSize;

        // Chef need to be facing right Assembly Station
        gp.stations[11] = new OBJ_AssemblyStation(7);
        gp.stations[11].screenX = 9 * gp.tileSize;
        gp.stations[11].screenY = 1 * gp.tileSize;

        // Chef need to be facing left Assembly Station
        gp.stations[12] = new OBJ_AssemblyStation(6);
        gp.stations[12].screenX = 5 * gp.tileSize;
        gp.stations[12].screenY = 1 * gp.tileSize;

        // Chef need to be facing left Assembly Station
        gp.stations[13] = new OBJ_AssemblyStation(2);
        gp.stations[13].screenX = 5 * gp.tileSize;
        gp.stations[13].screenY = 6 * gp.tileSize;

        // Chef need to be facing left Assembly Station
        gp.stations[14] = new OBJ_AssemblyStation(4);
        gp.stations[14].screenX = 5 * gp.tileSize;
        gp.stations[14].screenY = 7 * gp.tileSize;
        
        // unreachable to chef Assembly Station
        gp.stations[15] = new OBJ_AssemblyStation(6);
        gp.stations[15].screenX = 5 * gp.tileSize;
        gp.stations[15].screenY = 8 * gp.tileSize;

        // Chef need to be facing down Assembly Station
        gp.stations[16] = new OBJ_AssemblyStation(7);
        gp.stations[16].screenX = 6 * gp.tileSize;
        gp.stations[16].screenY = 8 * gp.tileSize;

        // Chef need to be facing down Assembly Station
        gp.stations[17] = new OBJ_AssemblyStation(6);
        gp.stations[17].screenX = 8 * gp.tileSize;
        gp.stations[17].screenY = 8 * gp.tileSize;

        // unreachable to chef Assembly Station
        gp.stations[18] = new OBJ_AssemblyStation(7);
        gp.stations[18].screenX = 9 * gp.tileSize;
        gp.stations[18].screenY = 8 * gp.tileSize;

        // Chef need to be facing right Assembly Station
        gp.stations[19] = new OBJ_AssemblyStation(5);
        gp.stations[19].screenX = 9 * gp.tileSize;
        gp.stations[19].screenY = 7 * gp.tileSize;

        // Chef need to be facing right Assembly Station
        gp.stations[20] = new OBJ_AssemblyStation(3);
        gp.stations[20].screenX = 9 * gp.tileSize;
        gp.stations[20].screenY = 6 * gp.tileSize;

        // Chef need to be facing right Assembly Station
        gp.stations[21] = new OBJ_AssemblyStation(3);
        gp.stations[21].screenX = 13 * gp.tileSize;
        gp.stations[21].screenY = 1 * gp.tileSize;

        // Chef need to be facing right Assembly Station
        gp.stations[22] = new OBJ_AssemblyStation(3);
        gp.stations[22].screenX = 13 * gp.tileSize;
        gp.stations[22].screenY = 5 * gp.tileSize;

        // Chef need to be facing right Assembly Station
        gp.stations[23] = new OBJ_AssemblyStation(5);
        gp.stations[23].screenX = 13 * gp.tileSize;
        gp.stations[23].screenY = 6 * gp.tileSize;

        // Chef need to be facing right Assembly Station
        gp.stations[24] = new OBJ_AssemblyStation(7);
        gp.stations[24].screenX = 13 * gp.tileSize;
        gp.stations[24].screenY = 7 * gp.tileSize;

        // __________________WASHING STATION____________________
        // 1. Buat Station Cuci (Kiri)
        OBJ_WashingStation washS = new OBJ_WashingStation();
        washS.screenX = gp.tileSize * 1;
        washS.screenY = gp.tileSize * 7;
        gp.stations[25] = washS;

        // 2. Buat Station Output (Kanan)
        OBJ_WashingStation_Output washOut = new OBJ_WashingStation_Output();
        washOut.screenX = gp.tileSize * 2; // Sebelahnya
        washOut.screenY = gp.tileSize * 7;
        gp.stations[26] = washOut;

        // 3. HUBUNGKAN KEDUANYA (PENTING!)
        washS.setOutputStation(washOut);

        // __________________PLATE STORAGE & SERVING COUNTER____________________

        // 1. Buat Plate Storage dulu
        OBJ_PlateStorage pStorage = new OBJ_PlateStorage();
        pStorage.screenX = 13 * gp.tileSize; 
        pStorage.screenY = 2 * gp.tileSize;
        gp.stations[27] = pStorage; 

        // 2. Buat Serving Counter dan masukkan link pStorage
        OBJ_ServingCounter sCounter1 = new OBJ_ServingCounter(pStorage);
        sCounter1.screenX = 13 * gp.tileSize;
        sCounter1.screenY = 3 * gp.tileSize;
        gp.stations[28] = sCounter1;

        OBJ_ServingCounter sCounter2 = new OBJ_ServingCounter(pStorage);
        sCounter2.screenX = 13 * gp.tileSize;
        sCounter2.screenY = 4 * gp.tileSize;
        gp.stations[29] = sCounter2;

        // __________________INGREDIENT STORAGE____________________
         // 1. Meat Storage
        gp.stations[30] = new OBJ_IngredientStorage(new OBJ_Meat()); // Masukkan dulu!
        gp.stations[30].screenX = 0 * gp.tileSize; // Baru set koordinat
        gp.stations[30].screenY = 2 * gp.tileSize;

        // 2. Bun Storage
        gp.stations[31] = new OBJ_IngredientStorage(new OBJ_Tomato());
        gp.stations[31].screenX = 0 * gp.tileSize;
        gp.stations[31].screenY = 4 * gp.tileSize;

        // 3. Cheese Storage
        gp.stations[32] = new OBJ_IngredientStorage(new OBJ_Cheese());
        gp.stations[32].screenX = 0 * gp.tileSize;
        gp.stations[32].screenY = 6 * gp.tileSize;

        // 4. Tomato Storage
        gp.stations[33] = new OBJ_IngredientStorage(new OBJ_Bun());
        gp.stations[33].screenX = 7 * gp.tileSize;
        gp.stations[33].screenY = 0 * gp.tileSize;

        // 5. Lettuce Storage
        gp.stations[34] = new OBJ_IngredientStorage(new OBJ_Lettuce());
        gp.stations[34].screenX = 7 * gp.tileSize;
        gp.stations[34].screenY = 8 * gp.tileSize;

        // __________________TRASH STATION____________________
        gp.stations[35] = new OBJ_TrashStation();
        gp.stations[35].screenX = 13 * gp.tileSize;
        gp.stations[35].screenY = 8 * gp.tileSize;

        // __________________CUTTING STATION____________________
        gp.stations[36] = new OBJ_CuttingStation();
        gp.stations[36].screenX = 0 * gp.tileSize;
        gp.stations[36].screenY = 1 * gp.tileSize;

        gp.stations[37] = new OBJ_CuttingStation();
        gp.stations[37].screenX = 0 * gp.tileSize;
        gp.stations[37].screenY = 3 * gp.tileSize;

        gp.stations[38] = new OBJ_CuttingStation();
        gp.stations[38].screenX = 0 * gp.tileSize;
        gp.stations[38].screenY = 5 * gp.tileSize;

    }
}

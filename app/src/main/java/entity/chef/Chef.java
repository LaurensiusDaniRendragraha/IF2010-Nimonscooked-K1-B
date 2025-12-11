package entity.chef;

import java.awt.Rectangle;

import actions.AssemblyAction;
import actions.CookingAction;
import actions.CuttingAction;
import actions.ServingAction;
import actions.TrashAction;
import actions.WashingAction;
import main.GamePanel;
import object.GameObject;
import object.items.Item;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;
import object.items.kitchen_utensils.KitchenUtensil;
import object.items.kitchen_utensils.OBJ_FryingPan;
import object.stations.OBJ_CookingStation;
import object.stations.OBJ_CuttingStation;
import object.stations.OBJ_IngredientStorage;
import object.stations.OBJ_PlateStorage;
import object.stations.OBJ_ServingCounter;
import object.stations.OBJ_TrashStation;
import object.stations.OBJ_WashingStation;
import object.stations.OBJ_WashingStation_Output;
import object.stations.Station;

public class Chef {
    
    private GamePanel gp;

    // IDENTITAS CHEF (PENTING BUAT BEDAIN CHEF A n CHEF B)
    public int id;
    public String name;

    // DATA CHEF
    // Inventory (1 Slot) - Ini data utama chef
    public Item heldItem = null; 
    
    // BUSY STATE (kalo kata gpt pake volatile agar thread-safe, idk)
    public volatile boolean isBusy = false;

    public Chef(GamePanel gp, int id, String name) {
        this.gp = gp;
        this.id = id;
        this.name = name;
    }

    // Getter & Setter buat item di inventory chef
    public Item getHeldItem() { 
        return heldItem; 
    }
    public void setHeldItem(Item item) { 
        this.heldItem = item; 
    }

    public void throwItem(String direction, int chefX, int chefY) {
        // 1. Validasi: Harus pegang item
        if (heldItem == null) {
            return;
        }

        // 2. Validasi: Harus Ingredient ATAU KitchenUtensil, ya emang cuman ada itu sih but still
        boolean isIngredient = heldItem instanceof Ingredient;
        boolean isUtensil = heldItem instanceof KitchenUtensil;

        if (!isIngredient && !isUtensil) {
            System.out.println("Cannot throw this item!");
            return;
        }

        // 2. Validasi State (Hanya untuk Ingredient)
        // Kalau Utensil (Panci/Piring), kita izinkan lempar bebas (walaupun ada isinya)
        if (isIngredient) {
            Ingredient ing = (Ingredient) heldItem;
            if (ing.getIngredientState() == IngredientState.COOKED || ing.getIngredientState() == IngredientState.BURNED) {
                System.out.println("Cannot throw cooked food directly!");
                return;
            }
        }

        // 4. Hitung Target Posisi (2 Tile ke depan)
        int tileDistance = gp.tileSize;
        
        // Cek Tile 1 (Depan Muka)
        int tile1X = chefX;
        int tile1Y = chefY;
        
        // Cek Tile 2 (Jarak Jauh)
        int tile2X = chefX;
        int tile2Y = chefY;

        
        switch (direction) {
            case "up":    tile1Y -= tileDistance; tile2Y -= (tileDistance * 2); break;
            case "down":  tile1Y += tileDistance; tile2Y += (tileDistance * 2); break;
            case "left":  tile1X -= tileDistance; tile2X -= (tileDistance * 2); break;
            case "right": tile1X += tileDistance; tile2X += (tileDistance * 2); break;
        }

        // 1. Cek Station di Tile 1 (Jarak Dekat)
        int stationIndex1 = getStationIndexAt(tile1X, tile1Y);
        if (stationIndex1 != -1) {
            Station s = gp.stations[stationIndex1];

            // Jika target adalah Trash Station DAN yang dilempar adalah Panci/Piring
            if (s instanceof OBJ_TrashStation && isUtensil) {
                System.out.println("Bonk! Utensil hit the Trash Station.");
                // Anggap nabrak tembok -> Jatuh di kaki sendiri
                dropToFloor(chefX, chefY, isIngredient, isUtensil); 
                return;
            }

            // Ada station di depan muka! Lempar ke sini.
            tryThrowToStation(stationIndex1, chefX, chefY);
            return;
        }

        // 2. Cek Tembok di Tile 1
        if (isWall(tile1X, tile1Y)) {
            // Nabrak tembok jarak dekat -> Jatuh di kaki sendiri
            dropToFloor(chefX, chefY, isIngredient, isUtensil);
            return;
        }

        // 3. Cek Station di Tile 2 (Jarak Jauh)
        // (Hanya sampai sini kalau Tile 1 kosong dan bukan tembok)
        int stationIndex2 = getStationIndexAt(tile2X, tile2Y);
        if (stationIndex2 != -1) {
            Station s = gp.stations[stationIndex2];

            if (s instanceof OBJ_TrashStation && isUtensil) {
                System.out.println("Bonk! Utensil hit the Trash Station.");
                // Anggap nabrak tembok -> Jatuh di Tile 1 (sebelum tong sampah)
                dropToFloor(tile1X, tile1Y, isIngredient, isUtensil);
                return;
            }
            
            tryThrowToStation(stationIndex2, tile1X, tile1Y);
            return;
        }

        // 4. Cek Tembok di Tile 2
        if (isWall(tile2X, tile2Y)) {
            // Nabrak tembok jarak jauh -> Jatuh di Tile 1
            dropToFloor(tile1X, tile1Y, isIngredient, isUtensil);
            return;
        }

        // 5. Tidak ada halangan -> Jatuh di Tile 2 (Max Range)
        dropToFloor(tile2X, tile2Y, isIngredient, isUtensil);
    }

    // Helper untuk melempar ke station
    private void tryThrowToStation(int index, int bounceX, int bounceY) {
        Station s = gp.stations[index];
        if (s instanceof OBJ_WashingStation_Output) {
             System.out.println("Bonk! Cannot throw to Output Station.");
             // Mental jatuh ke lantai (Bounce)
             dropToFloor(bounceX, bounceY, heldItem instanceof Ingredient, heldItem instanceof KitchenUtensil);
             return;
        }
        if (s instanceof OBJ_WashingStation) {
            // Cek apakah barangnya Piring Kotor?
            if (heldItem instanceof object.items.kitchen_utensils.OBJ_Plate) {
                object.items.kitchen_utensils.OBJ_Plate p = (object.items.kitchen_utensils.OBJ_Plate) heldItem;
                
                if (!p.isClean()) {
                    // Jika Piring Kotor -> Masuk ke Stack (Sah)
                    ((OBJ_WashingStation) s).addDirtyPlate(p);
                    this.heldItem = null;
                    System.out.println("Threw dirty plate into sink!");
                    return;
                }
            }
            
            // Jika BUKAN Piring Kotor (Misal: Panci, Ingredient, Piring Bersih) -> MENTAL
            System.out.println("Bonk! Can only throw dirty plates into sink.");
            dropToFloor(bounceX, bounceY, heldItem instanceof Ingredient, heldItem instanceof KitchenUtensil);
            return;
        }
        if (s instanceof OBJ_PlateStorage) {
            System.out.println("Bonk! Cannot throw to Plate Storage.");
            dropToFloor(bounceX, bounceY, heldItem instanceof Ingredient, heldItem instanceof KitchenUtensil);
            return;
        }
        if (s instanceof OBJ_CuttingStation) {
            if (!(heldItem instanceof Ingredient)) {
                System.out.println("Bonk! Only ingredients can be on Cutting Station.");
                dropToFloor(bounceX, bounceY, heldItem instanceof Ingredient, heldItem instanceof KitchenUtensil);
                return;
            }
        }
        if (s instanceof OBJ_ServingCounter) {
            // Jalankan ServingAction secara manual saat dilempar
            // ServingAction akan mengecek heldItem, memproses skor, dan mengambil item dari tangan
            if (new ServingAction(gp, this, s).execute()) {
                System.out.println("Served via Throw!");
                return; // Sukses serve, item sudah hilang dari tangan
            }
            // Jika gagal (misal piring kosong), lanjut ke logic drop biasa (itemOnTop)
        }
        if (s instanceof OBJ_TrashStation) {
            ((OBJ_TrashStation) s).openLid();
            this.heldItem = null;
            System.out.println("Threw item directly into Trash!");
            return; 
        }
        if (s.itemOnTop == null) {
            s.itemOnTop = heldItem;
            this.heldItem = null;
            System.out.println("Threw item onto Station!");
        } else {
            System.out.println("Station occupied!");
            dropToFloor(bounceX, bounceY, heldItem instanceof Ingredient, heldItem instanceof KitchenUtensil);
        }
    }

    // Helper untuk menjatuhkan ke lantai
    private void dropToFloor(int x, int y, boolean isIng, boolean isUt) {
        heldItem.screenX = x;
        heldItem.screenY = y;
        
        if (isIng) {
            gp.activeIngredients.add((Ingredient) heldItem);
        } else if (isUt) {
            if (!gp.utensils.contains((KitchenUtensil) heldItem)) {
                gp.utensils.add((KitchenUtensil) heldItem);
            }
        }
        this.heldItem = null;
        System.out.println("Threw item to floor!");
    }

    // Helper: Cek apakah koordinat tersebut adalah Tembok
    private boolean isWall(int x, int y) {
        int col = x / gp.tileSize;
        int row = y / gp.tileSize;
        
        if (col < 0 || col >= gp.maxScreenCol || row < 0 || row >= gp.maxScreenRow) return true;

        int tileNum = gp.tileM.mapTileNum[col][row];
        return gp.tileM.tiles[tileNum].collision;
    }

    // Helper: Cek apakah ada Station di koordinat tersebut
    private int getStationIndexAt(int x, int y) {
        // Kita pakai hitbox sederhana (titik tengah tile)
        int centerX = x + gp.tileSize/2;
        int centerY = y + gp.tileSize/2;

        for (int i = 0; i < gp.stations.length; i++) {
            if (gp.stations[i] != null) {
                Station s = gp.stations[i];
                // Cek apakah titik target ada di dalam area solid station
                if (centerX > s.screenX && centerX < s.screenX + gp.tileSize &&
                    centerY > s.screenY && centerY < s.screenY + gp.tileSize) {
                    return i;
                }
            }
        }
        return -1;
    }
    
    // _________________________________________________________________________________________________________
    // --- LOGIC INTERAKSI ---
    // Method ini dipanggil oleh ChefUI ketika tombol aksi ditekan
    public void interact(int i, int chefX, int chefY, String direction) {
        
        // 1. INTERAKSI DENGAN STATION (Index valid)
        // Jika tidak ada object di depan (index 999), return
        if (i != 999) {
            GameObject obj = gp.stations[i];
            
            // Pastikan object yang diinteraksi adalah Station (Container)
            if (obj instanceof Station) {
                Station station = (Station) obj;

                // --- A. PRIORITY ACTIONS (Butuh Class Action Khusus) ---
                // Cek apakah station ini memicu aksi spesial?

                // Cooking
                if (station instanceof OBJ_CookingStation) {
                    if (new CookingAction(gp, this, station).execute()) return;
                }
                // Serving
                if (station instanceof OBJ_ServingCounter) {
                    if (new ServingAction(gp, this, station).execute()) return;
                }
                // Trash
                if (station instanceof OBJ_TrashStation) {
                    if (new TrashAction(gp, this, station).execute()) return;
                }
                // Assembly / General Place
                if (new AssemblyAction(gp, this, station).execute()) return;
                
                // --- B. BASIC INTERACTION (Ambil/Taruh Biasa) ---
                // Jika tidak ada aksi spesial yang terjadi, lakukan logika dasar
                handlePickUpOrDrop(station);
            }
        }

        // KASUS 2: INTERAKSI DENGAN LANTAI (Floor Pickup)
        // Jika tidak ada station (i == 999) DAN tangan kosong
        if (i == 999 && heldItem == null) {
            tryPickUpFromFloor(chefX, chefY, direction);
        }
    }

    public void performAction(int i) {
        if (i != 999) {
            GameObject obj = gp.stations[i];
            if (obj instanceof Station) {
                Station station = (Station) obj;

                // CUTTING
                if (station instanceof OBJ_CuttingStation) {
                    // CuttingAction akan handle logic busy state
                    new CuttingAction(gp, this, station).execute();
                }

                // WASHING
                if (station instanceof OBJ_WashingStation) {
                    // WashingAction akan handle logic busy state
                    new WashingAction(gp, this, station).execute();
                }
            }
        }
    }

    // METHOD KHUSUS LOGIKA AMBIL/TARUH SEDERHANA
    private void handlePickUpOrDrop(Station station) {
        
        // ambil piring bersih
        if (station instanceof OBJ_WashingStation_Output) {
            OBJ_WashingStation_Output outStation = (OBJ_WashingStation_Output) station;
            
            // Jika tangan kosong & ada piring di stack -> AMBIL
            if (heldItem == null && !outStation.cleanPlates.isEmpty()) {
                this.heldItem = outStation.takeCleanPlate();
                System.out.println("Took clean plate from Output Stack");
                return; 
            }
            
            // Jika tangan ada barang -> CEGAH DROP (Output station gaboleh ditaruh barang sembarangan)
            if (heldItem != null) {
                System.out.println("Cannot place items manually on Output Station.");
                return;
            }
            
            // Jika stack kosong & tangan kosong -> Do nothing
            return;
        }

        // taruh piring kotor
        if (station instanceof OBJ_WashingStation && heldItem instanceof object.items.kitchen_utensils.OBJ_Plate) {
            OBJ_WashingStation washStation = (OBJ_WashingStation) station;
            object.items.kitchen_utensils.OBJ_Plate plate = (object.items.kitchen_utensils.OBJ_Plate) heldItem;

            // Hanya terima piring kotor
            if (!plate.isClean()) {
                // Masukkan ke dalam Stack, BUKAN ke itemOnTop
                washStation.addDirtyPlate(plate); 
                
                this.heldItem = null; // Tangan kosong
                System.out.println("Dropped dirty plate into Sink Stack");
                return; 
            } else {
                System.out.println("Cannot wash clean plate!");
                return;
            }
        }
        
        // 3. General Pick Up (Meja Biasa)
        // Syarat: Tangan kosong & Meja ada barang
        if (heldItem == null && station.itemOnTop != null) {
            
            if (station instanceof OBJ_CuttingStation) {
                OBJ_CuttingStation cs = (OBJ_CuttingStation) station;
                
                // If timer > 0 (mid-process), BLOCK PICKUP
                if (cs.isProcessing()) {
                    System.out.println("Item is locked! Finish chopping first.");
                    return; 
                }
            }

            this.heldItem = station.itemOnTop;
            station.itemOnTop = null;
            System.out.println("Picked up " + heldItem.name + " from top of " + station.name);
            return; // STOP DI SINI
        }

        // 1. Plate Storage (Hanya bisa ambil)
        if (station instanceof OBJ_PlateStorage) {
            OBJ_PlateStorage ps = (OBJ_PlateStorage) station;
            if (heldItem == null) {
                heldItem = ps.takePlate();
                if (heldItem != null) {
                    System.out.println("Took a plate");
                }
            }
            return; // Selesai
        }

        // 2. Ingredient Storage (Hanya bisa ambil)
        if (station instanceof OBJ_IngredientStorage) {
            if (heldItem == null) {
                heldItem = ((OBJ_IngredientStorage)station).getIngredient();
                System.out.println("Took ingredient from storage");
            }
            return; // Selesai
        }
        
        // 4. General Drop (Meja Biasa)
        // Syarat: Tangan ada barang & Meja kosong & Bukan CookingStation
        else if (heldItem != null && station.itemOnTop == null) {

            if (station instanceof OBJ_CookingStation) {
                // Hanya boleh menaruh Frying Pan di atas Kompor
                if (!(heldItem instanceof OBJ_FryingPan)) {
                    System.out.println("Cannot place " + heldItem.name + " directly on Stove! Use a Pan.");
                    return; // Batalkan aksi drop
                }
            }

            if (station instanceof OBJ_TrashStation) {
                System.out.println("Cannot place item on top of Trash! Use Interact to throw away.");
                return;
            }

            if (station instanceof OBJ_WashingStation) {
                System.out.println("Cannot place items on top of Sink! Only dirty plates go inside.");
                return;
            }

            if (station instanceof OBJ_PlateStorage) {
                System.out.println("Cannot place items on Plate Storage!");
                return;
            }

            if (station instanceof OBJ_CuttingStation) {
                if (!(heldItem instanceof Ingredient)) {
                    System.out.println("Cannot place Utensils on Cutting Station! Only Ingredients.");
                    return;
                }
            }

            station.itemOnTop = heldItem;
            this.heldItem = null;
            System.out.println("Dropped " + station.itemOnTop.name);
        }
    }

    // Method Baru: Mencari item di lantai (Cek Collision dengan Badan Chef)
    private void tryPickUpFromFloor(int chefX, int chefY, String direction) {
        
        // 1. Buat Area Pickup di Sekitar Badan Chef
        // Kita pakai hitbox chef saat ini, tapi sedikit diperbesar agar lebih mudah mengambil
        int reach = 10; // Jarak jangkauan tambahan (pixel)
        Rectangle pickupArea = new Rectangle(
            chefX - reach, 
            chefY - reach, 
            gp.tileSize + (reach * 2), 
            gp.tileSize + (reach * 2)
        );

        // 2. Cek Ingredients di Lantai
        for (int k = 0; k < gp.activeIngredients.size(); k++) {
            Ingredient ing = gp.activeIngredients.get(k);
            if (ing != null) {
                // Buat hitbox item
                Rectangle itemArea = new Rectangle(ing.screenX, ing.screenY, gp.tileSize, gp.tileSize);

                // LOGIC BARU: Jika area chef BERSENTUHAN dengan area item
                if (pickupArea.intersects(itemArea)) {
                    // KETEMU! Ambil item
                    this.heldItem = ing;
                    gp.activeIngredients.remove(k); 
                    System.out.println("Picked up " + ing.name + " from floor (Collision).");
                    return;
                }
            }
        }

        // 3. Cek Utensils di Lantai (Panci/Piring)
        for (int k = 0; k < gp.utensils.size(); k++) {
            KitchenUtensil ut = gp.utensils.get(k);
            
            // Validasi: Pastikan tidak sedang dipegang atau di station
            boolean isHeld = (gp.chef1.heldItem == ut || gp.chef2.heldItem == ut);
            boolean isOnStation = false;
            for(Station s : gp.stations) {
                if(s != null && s.itemOnTop == ut) { isOnStation = true; break; }
            }

            if (ut != null && !isHeld && !isOnStation) {
                Rectangle itemArea = new Rectangle(ut.screenX, ut.screenY, gp.tileSize, gp.tileSize);

                if (pickupArea.intersects(itemArea)) {
                    this.heldItem = ut;
                    System.out.println("Picked up " + ut.name + " from floor (Collision).");
                    return;
                }
            }
        }
    }
}
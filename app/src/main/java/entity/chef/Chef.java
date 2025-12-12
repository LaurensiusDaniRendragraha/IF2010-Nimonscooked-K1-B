package entity.chef;

import java.awt.Rectangle;

import actions.*;
import main.GamePanel;
import object.GameObject;
import object.items.Item;
import object.items.ingredients.Ingredient;
import object.items.ingredients.IngredientState;
import object.items.kitchen_utensils.KitchenUtensil;
import object.items.kitchen_utensils.OBJ_FryingPan;
import object.items.kitchen_utensils.OBJ_Plate;
import object.stations.*;

public class Chef {
    
    private GamePanel gp;

    // IDENTITY
    public int id;
    public String name;

    // STATE
    public Item heldItem = null; 
    public volatile boolean isBusy = false;

    public Chef(GamePanel gp, int id, String name) {
        this.gp = gp;
        this.id = id;
        this.name = name;
    }

    // =================================================================================================
    // 1. MAIN INTERACTION ENTRY POINT (Pressed Enter)
    // =================================================================================================
    
    public void interact(int stationIndex, int chefX, int chefY, String direction) {
        
        int centerX = chefX + gp.tileSize / 2;
        int centerY = chefY + gp.tileSize / 2;
        
        int targetX = centerX;
        int targetY = centerY;
        int dist = gp.tileSize;

        switch (direction) {
            case "up":    targetY -= dist; break;
            case "down":  targetY += dist; break;
            case "left":  targetX -= dist; break;
            case "right": targetX += dist; break;
        }

        boolean isSolidWall = isWall(targetX, targetY);
        int stationAtFront = getStationIndexAt(targetX, targetY);

        if (isSolidWall && stationAtFront == -1) {
            System.out.println("Wall in front (No Station). Cannot interact.");
            return;
        }
        
        // Case A: Interacting with a Station
        if (stationIndex != 999) {
            interactWithStation(stationIndex);
            return;
        }

        // Case B: Interacting with Floor (No Station)
        if (heldItem == null) {
            pickUpFromFloor(chefX, chefY);
        } else {
            placeOnFloor(chefX, chefY, direction);
        }
    }

    // =================================================================================================
    // 2. STATION INTERACTION LOGIC
    // =================================================================================================

    private void interactWithStation(int index) {
        GameObject obj = gp.stations[index];
        if (!(obj instanceof Station)) return;
        
        Station station = (Station) obj;

        // A. Priority Actions (Special Logic)
        if (station instanceof OBJ_CookingStation && new CookingAction(gp, this, station).execute()) return;
        if (station instanceof OBJ_ServingCounter && new ServingAction(gp, this, station).execute()) return;
        if (station instanceof OBJ_TrashStation && new TrashAction(gp, this, station).execute()) return;
        if (new AssemblyAction(gp, this, station).execute()) return;

        // B. Basic Pick Up / Drop Logic
        handleStationTransfer(station);
    }

    // Handles moving items between Chef Hand <-> Station
    private void handleStationTransfer(Station station) {
        
        // =================================================================
        // 1. SPECIAL CASES (Washing Station)
        // =================================================================
        
        // A. Washing Output: Hanya bisa ambil piring bersih
        if (station instanceof OBJ_WashingStation_Output) {
            if (heldItem == null && !((OBJ_WashingStation_Output)station).cleanPlates.isEmpty()) {
                heldItem = ((OBJ_WashingStation_Output)station).takeCleanPlate();
                System.out.println("Took clean plate.");
            }
            return; 
        }

        // B. Washing Input: Hanya bisa taruh piring kotor
        if (station instanceof OBJ_WashingStation) {
            if (heldItem instanceof OBJ_Plate && !((OBJ_Plate)heldItem).isClean()) {
                ((OBJ_WashingStation)station).addDirtyPlate((OBJ_Plate)heldItem);
                heldItem = null;
                System.out.println("Dropped dirty plate.");
            } else if (heldItem != null) {
                System.out.println("Can only put dirty plates in sink.");
            }
            return; 
        }

        // =================================================================
        // 2. MERGE LOGIC (Tangan Ada Isi + Station Ada Isi)
        // =================================================================
        if (heldItem != null && station.itemOnTop != null) {
            
            // Case A: Tangan Bawa Bahan -> Masukkan ke Panci di Station
            if (heldItem instanceof Ingredient && station.itemOnTop instanceof OBJ_FryingPan) {
                OBJ_FryingPan pan = (OBJ_FryingPan) station.itemOnTop;
                Ingredient ing = (Ingredient) heldItem;
                
                if (pan.canAccept(ing)) {
                    pan.addIngredient(ing);
                    heldItem = null; 
                    System.out.println("Added " + ing.name + " to Pan on Station.");
                    return;
                }
            }

            // Case B: Tangan Bawa Panci -> Ambil Bahan di Station
            if (heldItem instanceof OBJ_FryingPan && station.itemOnTop instanceof Ingredient) {
                OBJ_FryingPan pan = (OBJ_FryingPan) heldItem;
                Ingredient ing = (Ingredient) station.itemOnTop;

                if (pan.canAccept(ing)) {
                    pan.addIngredient(ing);
                    station.itemOnTop = null; 
                    System.out.println("Scooped " + ing.name + " into Pan.");
                    return;
                }
            }
            
            return; // Jika tidak merge, jangan lakukan apa-apa (cegah overwrite)
        }

        // =================================================================
        // 3. PICK UP LOGIC (Tangan Kosong)
        // =================================================================
        if (heldItem == null) {
            
            // PRIORITAS UTAMA: Ambil Item yang ada di ATAS Station
            // (Ini berlaku untuk Ingredient Storage juga: Ambil item di atasnya dulu)
            if (station.itemOnTop != null) {
                // Cek Lock (Cutting Station sedang memotong)
                if (station instanceof OBJ_CuttingStation && ((OBJ_CuttingStation)station).isProcessing()) {
                    System.out.println("Item is locked! Finish chopping first.");
                    return;
                }
                
                heldItem = station.itemOnTop;
                station.itemOnTop = null;
                System.out.println("Picked up " + heldItem.name);
                return;
            }

            // PRIORITAS KEDUA: Jika Atas Kosong, Ambil dari DALAM Storage
            if (station instanceof OBJ_PlateStorage) {
                heldItem = ((OBJ_PlateStorage)station).takePlate();
                return;
            }
            if (station instanceof OBJ_IngredientStorage) {
                heldItem = ((OBJ_IngredientStorage)station).getIngredient();
                return;
            }
        }

        // =================================================================
        // 4. DROP LOGIC (Tangan Ada Isi + Station Kosong)
        // =================================================================
        if (heldItem != null && station.itemOnTop == null) {
            
            // Validasi Station Khusus
            if (station instanceof OBJ_CookingStation && !(heldItem instanceof OBJ_FryingPan)) {
                System.out.println("Only Pans go on Stove."); return;
            }
            if (station instanceof OBJ_CuttingStation && !(heldItem instanceof Ingredient)) {
                System.out.println("Only Ingredients go on Cutting Board."); return;
            }
            
            // --- ATURAN PLATE STORAGE: DILARANG TARUH ITEM ---
            if (station instanceof OBJ_PlateStorage) {
                System.out.println("Cannot place items on Plate Storage.");
                return;
            }
            
            if (station instanceof OBJ_TrashStation) {
                System.out.println("Cannot place items on top of Trash Can.");
                return;
            }

            // Eksekusi Drop
            station.itemOnTop = heldItem;
            heldItem = null;
            System.out.println("Placed " + station.itemOnTop.name);
        }
    }

    // =================================================================================================
    // 3. ACTION TRIGGER (Pressed V)
    // =================================================================================================

    public void performAction(int index) {
        if (index == 999) return;
        
        GameObject obj = gp.stations[index];
        if (obj instanceof Station) {
            Station station = (Station) obj;
            if (station instanceof OBJ_CuttingStation) new CuttingAction(gp, this, station).execute();
            if (station instanceof OBJ_WashingStation) new WashingAction(gp, this, station).execute();
        }
    }

    // =================================================================================================
    // 4. FLOOR INTERACTION LOGIC
    // =================================================================================================

    private void pickUpFromFloor(int chefX, int chefY) {
        Rectangle pickupArea = new Rectangle(chefX - 10, chefY - 10, gp.tileSize + 20, gp.tileSize + 20);

        // Check Ingredients
        for (int k = 0; k < gp.activeIngredients.size(); k++) {
            Ingredient ing = gp.activeIngredients.get(k);
            if (ing != null && pickupArea.intersects(new Rectangle(ing.screenX, ing.screenY, gp.tileSize, gp.tileSize))) {
                
                if (heldItem instanceof OBJ_FryingPan) {
                    OBJ_FryingPan pan = (OBJ_FryingPan) heldItem;
                    if (pan.canAccept(ing)) {
                        pan.addIngredient(ing);
                        gp.activeIngredients.remove(k); // Hapus bahan dari lantai
                        System.out.println("Put " + ing.name + " into Pan (Hand).");
                        return;
                    }
                }
                
                heldItem = ing;
                gp.activeIngredients.remove(k);
                System.out.println("Picked up " + ing.name);
                return;
            }
        }

        // Check Utensils
        for (KitchenUtensil ut : gp.utensils) {
            // Ensure not held by anyone & not on station
            boolean isHeld = (gp.chef1.heldItem == ut || gp.chef2.heldItem == ut);
            boolean onStation = false;
            for(Station s : gp.stations) { if(s != null && s.itemOnTop == ut) onStation = true; }

            if (!isHeld && !onStation && pickupArea.intersects(new Rectangle(ut.screenX, ut.screenY, gp.tileSize, gp.tileSize))) {

                if (heldItem instanceof Ingredient && ut instanceof OBJ_FryingPan) {
                    OBJ_FryingPan pan = (OBJ_FryingPan) ut;
                    Ingredient ing = (Ingredient) heldItem;
                    if (pan.canAccept(ing)) {
                        pan.addIngredient(ing);
                        heldItem = null; // Hapus bahan dari tangan
                        System.out.println("Put " + ing.name + " into Pan (Floor).");
                        return;
                    }
                }

                heldItem = ut;
                System.out.println("Picked up " + ut.name);
                return;
            }
        }
    }

    private void placeOnFloor(int chefX, int chefY, String direction) {
        int centerX = chefX + gp.tileSize / 2;
        int centerY = chefY + gp.tileSize / 2;
        
        int targetX = centerX;
        int targetY = centerY;
        int dist = gp.tileSize;

        switch (direction) {
            case "up":    targetY -= dist; break;
            case "down":  targetY += dist; break;
            case "left":  targetX -= dist; break;
            case "right": targetX += dist; break;
        }

        if (isWall(targetX, targetY)) {
            System.out.println("Cannot place inside wall.");
            return;
        }
        
        if (getStationIndexAt(targetX, targetY) != -1) {
            System.out.println("Cannot place inside station.");
            return;
        }

        int col = targetX / gp.tileSize;
        int row = targetY / gp.tileSize;
        int finalDropX = col * gp.tileSize;
        int finalDropY = row * gp.tileSize;

        dropItemAt(finalDropX, finalDropY);
    }

    // =================================================================================================
    // 5. THROWING LOGIC (Pressed Q)
    // =================================================================================================

    public void throwItem(String direction, int chefX, int chefY) {
        if (heldItem == null) return;

        boolean isIng = heldItem instanceof Ingredient;
        boolean isUtensil = heldItem instanceof KitchenUtensil;
        if (!isIng && !isUtensil) return;

        // Prevent throwing cooked food directly
        if (isIng) {
            IngredientState state = ((Ingredient)heldItem).getIngredientState();
            if (state == IngredientState.COOKED || state == IngredientState.BURNED) return;
        }

        int dist = gp.tileSize;
        int x1 = chefX, y1 = chefY; // Tile 1 (Depan Chef)
        int x2 = chefX, y2 = chefY; // Tile 2 (2 Tile Depan Chef)

        switch (direction) {
            case "up":    y1 -= dist; y2 -= (dist * 2); break;
            case "down":  y1 += dist; y2 += (dist * 2); break;
            case "left":  x1 -= dist; x2 -= (dist * 2); break;
            case "right": x1 += dist; x2 += (dist * 2); break;
        }

        // 1. CEK TILE 1 (DEPAN MUKA)
        
        // A. Apakah ada Tembok? -> MENTAL (Jatuh di kaki)
        // PENTING: Cek ini DULUAN sebelum cek Station Tile 2
        if (isWall(x1, y1)) { 
            dropItemAt(chefX, chefY); 
            return; 
        }

        // B. Coba Lempar ke Station di Tile 1
        if (tryThrowToStation(x1, y1)) return; // Berhasil masuk/interaksi

        // C. Apakah ada Station di Tile 1 tapi ditolak (Bonk)? -> MENTAL
        if (getStationIndexAt(x1, y1) != -1) {
            dropItemAt(chefX, chefY);
            return;
        }

        // 2. CEK TILE 2 (JARAK JAUH) - Hanya sampai sini jika Tile 1 kosong & bukan tembok
        
        // A. Apakah ada Tembok di Tile 2? -> MENTAL (Jatuh di Tile 1)
        if (isWall(x2, y2)) { 
            dropItemAt(x1, y1); 
            return; 
        }

        // B. Coba Lempar ke Station di Tile 2
        if (tryThrowToStation(x2, y2)) return;

        // C. Apakah ada Station di Tile 2 tapi ditolak (Bonk)? -> MENTAL (Jatuh di Tile 1)
        if (getStationIndexAt(x2, y2) != -1) {
            dropItemAt(x1, y1);
            return;
        }

        // 3. LOLOS SEMUA -> JATUH DI TILE 2 (MAX RANGE)
        dropItemAt(x2, y2); 
    }

    private boolean tryThrowToStation(int x, int y) {
        int idx = getStationIndexAt(x, y);
        if (idx == -1) return false;

        Station s = gp.stations[idx];
        
        // Blockers

        if (s instanceof OBJ_WashingStation_Output || 
            s instanceof OBJ_PlateStorage ) {
            
            System.out.println("Bonk! Cannot throw items here."); 
            return false; // Will cause bounce in main method
        }
        
        if (s instanceof OBJ_CuttingStation && !(heldItem instanceof Ingredient)) {
            System.out.println("Bonk!"); return false;
        }
        if (s instanceof OBJ_TrashStation && heldItem instanceof KitchenUtensil) {
            System.out.println("Bonk!"); return false;
        }
        if (s instanceof OBJ_CookingStation && !(heldItem instanceof OBJ_FryingPan)) {
            System.out.println("Bonk! Only pans go on the stove."); 
            return false;
        }

        // Success Cases
        if (s instanceof OBJ_WashingStation && heldItem instanceof OBJ_Plate && !((OBJ_Plate)heldItem).isClean()) {
            ((OBJ_WashingStation)s).addDirtyPlate((OBJ_Plate)heldItem);
            heldItem = null;
            return true;
        }
        if (s instanceof OBJ_ServingCounter) {
            new ServingAction(gp, this, s).execute();
            return true; // Always return true to stop throw, even if serve failed
        }
        if (s instanceof OBJ_TrashStation) {
            ((OBJ_TrashStation)s).openLid();
            gp.playSE(6); // TRASH SOUND
            heldItem = null;
            return true;
        }
        
        // General Throw
        if (s.itemOnTop == null) {
            s.itemOnTop = heldItem;
            heldItem = null;
            return true;
        }
        
        return false; // Station occupied -> Bounce
    }

    // =================================================================================================
    // 6. UTILITIES
    // =================================================================================================

    private void dropItemAt(int x, int y) {
        heldItem.screenX = x;
        heldItem.screenY = y;
        if (heldItem instanceof Ingredient) gp.activeIngredients.add((Ingredient) heldItem);
        else if (heldItem instanceof KitchenUtensil && !gp.utensils.contains(heldItem)) gp.utensils.add((KitchenUtensil) heldItem);
        heldItem = null;
    }

    private boolean isWall(int x, int y) {
        int col = x / gp.tileSize;
        int row = y / gp.tileSize;
        if (col < 0 || col >= gp.maxScreenCol || row < 0 || row >= gp.maxScreenRow) return true;
        return gp.tileM.tiles[gp.tileM.mapTileNum[col][row]].collision;
    }

    private int getStationIndexAt(int x, int y) {
        int centerX = x + gp.tileSize/2;
        int centerY = y + gp.tileSize/2;
        for (int i = 0; i < gp.stations.length; i++) {
            if (gp.stations[i] != null) {
                Station s = gp.stations[i];
                if (centerX > s.screenX && centerX < s.screenX + gp.tileSize &&
                    centerY > s.screenY && centerY < s.screenY + gp.tileSize) return i;
            }
        }
        return -1;
    }
    
    // Getters Setters
    public Item getHeldItem() { return heldItem; }
    public void setHeldItem(Item item) { this.heldItem = item; }
}
package stations;

import entity.Chef;
import world.Tile;

public abstract class Station extends Tile {
    public Station() {
        super();
        this.walkable = false; // Station tidak bisa dilewati
    }

    // Method wajib untuk semua station
    public abstract void interact(Chef chef);
    
    // Helper method
    public boolean canPlaceItem() {
        return true; 
    }
}
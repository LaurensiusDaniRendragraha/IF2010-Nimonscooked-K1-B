package world;

public class Tile {
    protected boolean walkable;
    
    public Tile() {
        this.walkable = true; // Default bisa dilewati
    }
    
    public boolean isWalkable() {
        return walkable;
    }
    
    public void setWalkable(boolean walkable) {
        this.walkable = walkable;
    }
}

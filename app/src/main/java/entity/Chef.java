package entity;

import items.Item;

public class Chef {
    private String name;
    private int x;
    private int y;
    private Item heldItem;
    private boolean busy;
    
    public Chef() {
        this.name = "Chef";
        this.x = 0;
        this.y = 0;
        this.heldItem = null;
        this.busy = false;
    }
    
    public Chef(String name) {
        this.name = name;
        this.x = 0;
        this.y = 0;
        this.heldItem = null;
        this.busy = false;
    }
    
    public String getName() {
        return name;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public Item getHeldItem() {
        return heldItem;
    }
    
    public void setHeldItem(Item item) {
        this.heldItem = item;
    }
    
    public boolean isBusy() {
        return busy;
    }
    
    public void setBusy(boolean busy) {
        this.busy = busy;
    }
}

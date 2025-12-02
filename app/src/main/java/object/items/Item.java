package object.items;

import object.GameObject;

public abstract class Item extends GameObject {
    // Items might have specific attributes like if they are burnt
    public boolean isHeld = false; 

    public Item (String name) {
        super.name = name;
    }

    public String getName() {
        return this.name;
    }
}
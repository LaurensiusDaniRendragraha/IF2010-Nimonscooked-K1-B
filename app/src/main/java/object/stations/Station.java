package object.stations;

import java.util.HashSet;
import java.util.Set;

import object.GameObject;
import object.items.Item;
import entity.chef.Chef;

public abstract class Station extends GameObject {
    private String name;
    private Set<Item> currentItems;

    public Station(String name) {
        this.name = name;
        this.currentItems = new HashSet<>();
    }

    public void setCurrentItem(Item item) {
        currentItems.add(item);
    }

    public Set<Item> getCurrentItems() {
        return new HashSet<>(this.currentItems);
    }

    public void removeItemStation(Item item) {
        currentItems.remove(item);
    }

    public String getName() {
        return this.name;
    }

    public abstract void interact(Chef chef);
}
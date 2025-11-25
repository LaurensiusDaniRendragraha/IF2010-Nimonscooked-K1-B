package items;

public abstract class Item extends GameObject {
    private String name;

    public Item (String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
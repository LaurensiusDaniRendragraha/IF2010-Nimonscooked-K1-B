package object.items;

public class Plate extends KitchenUtensil {
    private boolean isClean;

    public Plate() {
        super("Plate");
        this.isClean = true;
    }

    public boolean isClean() {
        return this.isClean;
    }

    public void setClean(boolean status) {
        this.isClean = status;
    }
}
package object.items.kitchen_utensils;

public class OBJ_Plate extends KitchenUtensil {
    private boolean isClean;

    public OBJ_Plate() {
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
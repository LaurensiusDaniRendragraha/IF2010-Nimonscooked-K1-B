package items;

public class Ingredient extends Item {
    private boolean chopped;
    
    public Ingredient() {
        super("Ingredient");
        this.chopped = false;
    }
    
    public Ingredient(String name) {
        super(name);
        this.chopped = false;
    }
    
    public void chop() {
        this.chopped = true;
        System.out.println(getName() + " sudah dipotong!");
    }
    
    public boolean isChopped() {
        return chopped;
    }
}

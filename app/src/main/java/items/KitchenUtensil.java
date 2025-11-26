package items;

import java.util.ArrayList;
import java.util.List;

public class KitchenUtensil extends Item {
    private List<Item> contents;
    
    public KitchenUtensil() {
        super("KitchenUtensil");
        this.contents = new ArrayList<>();
    }
    
    public KitchenUtensil(String name) {
        super(name);
        this.contents = new ArrayList<>();
    }
    
    public void addContent(Item item) {
        contents.add(item);
    }
    
    public List<Item> getContents() {
        return contents;
    }
    
    public void clearContents() {
        contents.clear();
    }
    
    public boolean isEmpty() {
        return contents.isEmpty();
    }
}

package actions;

import main.GamePanel;
import entity.chef.Chef;

public abstract class Action {
    protected String name;
    protected GamePanel gp;
    protected Chef chef; // Chef yang melakukan aksi

    public Action(String name, GamePanel gp, Chef chef) {
        this.name = name;
        this.gp = gp;
        this.chef = chef;
    }

    // Method utama yang akan di-override oleh setiap aksi spesifik
    public abstract boolean execute();
}
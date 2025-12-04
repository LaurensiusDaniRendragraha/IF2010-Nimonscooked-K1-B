package object.stations;

import java.util.Queue;
import java.util.LinkedList;

import object.items.kitchen_utensils.OBJ_Plate;
import entity.chef.Chef;
import object.items.Item;

public class WashingStation extends Station {
    private Queue<OBJ_Plate> dirtyPlates;
    private Queue<OBJ_Plate> cleanPlates;
    private boolean inProgress;
    private long washingStartTime;

    public WashingStation() {
        super("Washing Station");
        this.dirtyPlates = new LinkedList<>();
        this.cleanPlates = new LinkedList<>();
        this.inProgress = false;
        this.washingStartTime = 0;
    }

    public void addDirtyPlates(OBJ_Plate plate) {
        if(plate.isClean()){
            return;
        }
        dirtyPlates.add(plate);
    }

    public void startWashing() {
        if(dirtyPlates.isEmpty() || inProgress){
            return;
        }

        inProgress = true;
        OBJ_Plate plate = dirtyPlates.poll();
        washingStartTime = System.currentTimeMillis();

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(3000);
                    plate.setClean(true);
                    cleanPlates.add(plate);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } finally{
                    inProgress = false;
                }
            }
        }).start();
    }

    public void checkWashingStatus() {
        if(!inProgress) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        long washTime = currentTime - washingStartTime;

        if(washTime >= 3000) {
            OBJ_Plate plate = dirtyPlates.peek();
            plate.setClean(true);
            cleanPlates.add(plate);
            inProgress = false;
        }
    }

    public void stopWashing() {
        if(inProgress) {
            inProgress = false;
        }
    }

    public void resumeWashing() {
        if(!dirtyPlates.isEmpty() && !inProgress){
            startWashing();
        }
    }

    @Override
    public void interact(Chef chef){
        Item currentItem = chef.getCurrentItem();

        if (currentItem instanceof OBJ_Plate) {
            OBJ_Plate plate = (OBJ_Plate) currentItem;
            if (!plate.isClean()) {
                addDirtyPlates(plate);
                chef.setCurrentItem(null);
                startWashing();
            }
            return;
        }
        if (currentItem == null && !cleanPlates.isEmpty()) {
            OBJ_Plate cleanPlate = cleanPlates.poll();
            chef.setCurrentItem(cleanPlate);
        }
    }
}
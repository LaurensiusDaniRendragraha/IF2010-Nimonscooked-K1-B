package object.stations;

import java.util.List;
import java.util.ArrayList;

import object.items.Dish;
import object.items.kitchen_utensils.OBJ_Plate;
import order.OrderManager;
import order.Order;
import entity.chef.Chef;
import object.items.Item;

public class ServingCounter extends Station {
    private OrderManager orderManager;
    private PlateStorage plateStorage;
    private int score;

    public ServingCounter(PlateStorage plateStorage, OrderManager orderManager) {
        super("Serving Counter");
        this.orderManager = orderManager;
        this.plateStorage = plateStorage;
        this.score = 0;
    }

    public void serveDish(Dish dish, OBJ_Plate plate){
        if(dish == null){       //kl dikasih plate kosongan (bukan dish)
            return;
        }

        boolean matched = orderManager.checkDish(dish);
        if(matched){
            plate.setClean(false);
        } else{
            plate.setClean(false);
        }

        new Thread(() ->{
            try {
                Thread.sleep(10000);
                plateStorage.addPlate(plate);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public void interact(Chef chef){
        Item currentItem = chef.getCurrentItem();

        if(currentItem instanceof OBJ_Plate){
            OBJ_Plate plate = (OBJ_Plate) currentItem;
            Dish currentDish = null;

            if(currentItem instanceof Dish){
                currentDish = (Dish) currentItem;
            }

            if(currentDish != null){
                serveDish(currentDish, plate);
            }
        }
    }

    public int getScore(){
        return score;
    }
}
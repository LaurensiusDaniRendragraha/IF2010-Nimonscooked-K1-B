package object.stations;

import java.util.List;
import java.util.ArrayList;

import object.items.Dish;
import object.items.kitchen_utensils.OBJ_Plate;
import order.Order;

public class ServingCounter extends Station {
    private List<Order> activeOrders;
    private PlateStorage plateStorage;
    private int score;

    public ServingCounter(PlateStorage plateStorage) {
        super("Serving Counter");
        this.activeOrders = new ArrayList<>();
        this.plateStorage = plateStorage;
        this.score = 0;
    }

    public void addOrder()
}
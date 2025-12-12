package main;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import object.items.Recipe;
import object.items.ingredients.IngredientState;
import object.items.kitchen_utensils.OBJ_Plate;
import order.Order;

public class OrderManager implements Runnable{

    GamePanel gp;
    public List<Order> activeOrders;
    public List<Recipe> availableRecipes;
    
    private int orderIdCounter = 1;
    private boolean isRunning = false;
    private Thread orderThread;
    
    private final int SPAWN_INTERVAL_MS = 7000; 
    private final int MAX_ORDERS = 5;

    public OrderManager(GamePanel gp) {
        this.gp = gp;
        this.activeOrders = new CopyOnWriteArrayList<>(); 
        this.availableRecipes = new CopyOnWriteArrayList<>(); 
        loadRecipes();
    }

    public void start() {
        if (isRunning) return;
        isRunning = true;
        orderThread = new Thread(this, "Order-Manager-Thread");
        orderThread.start();
    }

    public void stop() {
        isRunning = false;
    }

    @Override
    public void run() {
        long lastSpawnTime = System.currentTimeMillis();

        while (isRunning) {
            try {
                Thread.sleep(1000); 
                
                if (gp.gameState == gp.playState) {

                    // 1. Update Orders
                    for (Order order : activeOrders) {
                        order.update(); 
                        if (order.isExpired()) {
                            System.out.println("Order Expired!");
                            
                            // --- LOGIC PENALTY & FAIL ---
                            gp.score = Math.max(0, gp.score - order.getPenalty());
                            gp.failedOrders++;
                            gp.consecutiveFailedOrders++; // Tambah streak gagal
                            // ----------------------------

                            activeOrders.remove(order);
                            spawnNewOrder();
                        }
                    }

                    // 2. Spawn Logic
                    if (activeOrders.isEmpty()) {
                         spawnNewOrder();
                         lastSpawnTime = System.currentTimeMillis();
                    } else if (System.currentTimeMillis() - lastSpawnTime > SPAWN_INTERVAL_MS) {
                        if (activeOrders.size() < MAX_ORDERS) {
                            spawnNewOrder();
                            lastSpawnTime = System.currentTimeMillis();
                        }
                    }
                }
            } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    private void spawnNewOrder() {
        if (activeOrders.size() >= MAX_ORDERS) return;
        if (this.availableRecipes.isEmpty()) return;

        Random rand = new Random();
        Recipe randomRecipe = this.availableRecipes.get(rand.nextInt(this.availableRecipes.size()));
        
        // --- BALANCING REWARD/PENALTY BERDASARKAN RESEP ---
        int timeLimit = 60;
        int reward = 100;
        int penalty = 30;

        switch (randomRecipe.getName()) {
            case "Classic Burger": // 2 Bahan
                reward = 80; penalty = 30; timeLimit = 60;
                break;
            case "Cheese Burger": // 3 Bahan
                reward = 100; penalty = 40; timeLimit = 70;
                break;
            case "BLT Burger": // 4 Bahan
                reward = 120; penalty = 50; timeLimit = 80;
                break;
            case "Deluxe Burger": // 4 Bahan (Kompleks)
                reward = 150; penalty = 60; timeLimit = 90;
                break;
        }

        Order newOrder = new Order(orderIdCounter++, randomRecipe, timeLimit, reward, penalty);
        activeOrders.add(newOrder);
    }

    private void loadRecipes() {
        Recipe classicBurger = new Recipe("Classic Burger");
        classicBurger.addIngredient("Bun", IngredientState.RAW);
        classicBurger.addIngredient("Meat", IngredientState.COOKED);
        
        Recipe cheeseBurger = new Recipe("Cheese Burger");
        cheeseBurger.addIngredient("Bun", IngredientState.RAW);
        cheeseBurger.addIngredient("Meat", IngredientState.COOKED);
        cheeseBurger.addIngredient("Cheese", IngredientState.CHOPPED);

        Recipe BLT_Burger = new Recipe("BLT Burger");
        BLT_Burger.addIngredient("Bun", IngredientState.RAW);
        BLT_Burger.addIngredient("Lettuce", IngredientState.CHOPPED);
        BLT_Burger.addIngredient("Tomato", IngredientState.CHOPPED);
        BLT_Burger.addIngredient("Meat", IngredientState.COOKED);

        Recipe deluxeBurger = new Recipe("Deluxe Burger");
        deluxeBurger.addIngredient("Bun", IngredientState.RAW);
        deluxeBurger.addIngredient("Lettuce", IngredientState.CHOPPED);
        deluxeBurger.addIngredient("Meat", IngredientState.COOKED);
        deluxeBurger.addIngredient("Cheese", IngredientState.CHOPPED);
        
        this.availableRecipes.add(classicBurger);
        this.availableRecipes.add(cheeseBurger);
        this.availableRecipes.add(BLT_Burger);
        this.availableRecipes.add(deluxeBurger);
    }

    public boolean checkDish(OBJ_Plate plate) {
        for (Order order : activeOrders) {
            if (order.getRecipe().matches(plate)) {
                completeOrder(order);
                return true; 
            }
        }
        
        // Salah Resep
        System.out.println("Wrong Dish! Penalty applied.");
        gp.score = Math.max(0, gp.score - 10);
        // Salah resep tidak dihitung sebagai "Failed Order" yang mematikan game, 
        // tapi mengurangi skor.
        return false; 
    }

    private void completeOrder(Order order) {
        System.out.println("Order Completed: " + order.getRecipe().getName());
        
        gp.score += order.getReward();
        gp.successfulOrders++;
        gp.consecutiveFailedOrders = 0; // RESET STREAK GAGAL
        
        activeOrders.remove(order);
        spawnNewOrder();
    }

    public void reset() {
        this.activeOrders.clear();
        this.orderIdCounter = 1;
    }
}
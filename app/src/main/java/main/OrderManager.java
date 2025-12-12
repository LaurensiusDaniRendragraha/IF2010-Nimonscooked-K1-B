package main;

import java.awt.Color;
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
    
    private int SPAWN_INTERVAL_MS = 15000; // Default lebih lambat (10 detik)
    private int MAX_ORDERS = 5;

    public OrderManager(GamePanel gp) {
        this.gp = gp;
        this.activeOrders = new CopyOnWriteArrayList<>(); 
        this.availableRecipes = new CopyOnWriteArrayList<>(); 
        loadRecipes();
    }

    public void start() {
        
        // ATUR KESULITAN
        if (gp.currentDifficulty == 0) { // EASY
            SPAWN_INTERVAL_MS = 15000; // 15 Detik per order
            MAX_ORDERS = 3;            // Max 3 order sekaligus
        } else if (gp.currentDifficulty == 1) { // MEDIUM
            SPAWN_INTERVAL_MS = 10000; // 10 Detik
            MAX_ORDERS = 4;
        } else { // HARD
            SPAWN_INTERVAL_MS = 7000;  // 7 Detik
            MAX_ORDERS = 5;
        }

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
                            gp.playSE(2); // FAIL SOUND
                            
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

    // Method ini hanya untuk CEK VALIDITAS SAJA, tidak menambah skor langsung.
    public Order findMatchingOrder(OBJ_Plate plate) {
        for (Order order : activeOrders) {
            if (order.getRecipe().matches(plate)) {
                return order; // Kembalikan order yang cocok
            }
        }
        return null;
    }
    
    // Method ini dipanggil oleh ServingCounter SETELAH 10 detik
    public void finalizeOrder(Order order, boolean success) {
        if (success) {
            gp.playSE(1); // SUCCESS SOUND
            gp.score += order.getReward();
            gp.successfulOrders++;
            gp.consecutiveFailedOrders = 0;
            gp.showNotification("ORDER SERVED! +" + order.getReward(), Color.GREEN);
            
            activeOrders.remove(order);
            spawnNewOrder(); // Spawn pengganti
        } else {
            gp.playSE(2); // FAIL SOUND
            // Penalti salah resep
            gp.score = Math.max(0, gp.score - 10);
            gp.showNotification("WRONG DISH! -10", Color.RED);
        }
    }

    public void reset() {
        this.activeOrders.clear();
        this.orderIdCounter = 1;
    }
}
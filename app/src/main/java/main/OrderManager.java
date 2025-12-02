package main;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList; // Thread-safe List

import object.items.Recipe;
import object.items.ingredients.IngredientState;
import object.items.kitchen_utensils.OBJ_Plate;
import order.Order;

public class OrderManager implements Runnable{

    GamePanel gp;
    // Gunakan CopyOnWriteArrayList agar aman saat diakses UI (Main Thread) dan Logic (Order Thread) secara bersamaan
    public List<Order> activeOrders;
    public List<Recipe> availableRecipes;
    
    private int orderIdCounter = 1;
    private boolean isRunning = false;
    private Thread orderThread;
    
    private final int SPAWN_INTERVAL_MS = 7000; // 7 Detik
    private final int MAX_ORDERS = 5;

    public OrderManager(GamePanel gp) {
        this.gp = gp;
        this.activeOrders = new CopyOnWriteArrayList<>(); 
        this.availableRecipes = new CopyOnWriteArrayList<>(); // Resep jarang berubah, tapi aman pakai ini
        
        loadRecipes();
    }

    // --- THREAD CONTROL ---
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
                Thread.sleep(1000); // Update setiap 1 detik (Real-time)
                
                // Hanya proses order jika sedang PLAY STATE
                // Agar saat Pause atau Title, waktu order tidak berjalan.
                if (gp.gameState == gp.playState) {

                    // 1. Kurangi Waktu Order
                    for (Order order : activeOrders) {
                        order.update(); // Asumsi update() mengurangi detik, bukan frame // Kurangi 1 detik
                        if (order.isExpired()) {
                            System.out.println("Order Expired!");
                            gp.score = Math.max(0, gp.score - order.getPenalty());
                            activeOrders.remove(order);

                            // Opsional: Langsung spawn pengganti jika expired
                            spawnNewOrder();
                        }
                    }

                    // 2. Spawn Order Baru
                    // Logic: Jika kosong, spawn instant. Jika tidak, tunggu interval.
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

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Jika loop while selesai (karena stop() dipanggil), baru thread mati.
        System.out.println("Order Thread Stopped.");
    }

    private void spawnNewOrder() {
        // Jangan spawn jika sudah penuh (Safety check)
        if (activeOrders.size() >= MAX_ORDERS) return;
        if (this.availableRecipes.isEmpty()) return;

        Random rand = new Random();
        Recipe randomRecipe = this.availableRecipes.get(rand.nextInt(this.availableRecipes.size()));
        
        // Atribut Order: ID, Recipe, Time(60s), Reward(120), Penalty(50)
        Order newOrder = new Order(orderIdCounter++, randomRecipe, 60, 120, 50);
        activeOrders.add(newOrder);
        
        System.out.println("New Order Spawned: " + randomRecipe.getName());
    }

    private void loadRecipes() {
        // ... (Kode loadRecipes kamu sudah benar, biarkan saja) ...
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
        // Loop dari 0 (Depan) ke Belakang.
        // Ini memenuhi syarat FIFO: Jika ada 2 order sama, yang index 0 (paling lama) yang diambil.
        for (Order order : activeOrders) {
            if (order.getRecipe().matches(plate)) {
                completeOrder(order);
                return true; 
            }
        }
        
        System.out.println("Wrong Dish! Penalty applied.");
        gp.score -= 10; 
        if (gp.score < 0) gp.score = 0;
        
        return false; 
    }

    private void completeOrder(Order order) {
        System.out.println("Order Completed: " + order.getRecipe().getName());
        
        gp.score += order.getReward();
        
        // Hapus order yang selesai
        activeOrders.remove(order);
        
        // Aturan: Satu selesai -> Satu muncul
        spawnNewOrder();
    }

    public List<Order> getActiveOrders() {
        return activeOrders;
    }

    public void reset() {
        this.activeOrders.clear();
        this.orderIdCounter = 1;
        // Thread tetap berjalan (alive), tapi karena activeOrders kosong, dia akan idle menunggu spawn time
    }
}
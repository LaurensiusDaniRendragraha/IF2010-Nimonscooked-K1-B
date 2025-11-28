package order;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import main.GamePanel;
import object.items.Dish;
import object.items.Recipe;
import object.items.ingredients.IngredientState;

public class OrderManager {

    GamePanel gp;
    public List<Order> activeOrders;
    public List<Recipe> availableRecipes; // variabel utama untuk daftar resep
    
    private int orderIdCounter = 1;
    private int spawnTimer = 0;
    private final int SPAWN_INTERVAL = 600; // 10 seconds at 60 FPS

    public OrderManager(GamePanel gp) {
        this.gp = gp;
        this.activeOrders = new ArrayList<>();
        this.availableRecipes = new ArrayList<>();
        
        loadRecipes();
    }

    private void loadRecipes() {
        
        // Define the recipes here
        Recipe classicBurger = new Recipe("Classic Burger");
        classicBurger.addIngredient("Bun", IngredientState.RAW);
        classicBurger.addIngredient("Meat", IngredientState.COOKED);
        
        Recipe cheeseBurger = new Recipe("Cheese Burger");
        cheeseBurger.addIngredient("Bun", IngredientState.RAW);
        cheeseBurger.addIngredient("Meat", IngredientState.COOKED);
        cheeseBurger.addIngredient("Cheese", IngredientState.CHOPPED);

        Recipe BLT_Burger = new Recipe("BLT Burger");
        cheeseBurger.addIngredient("Bun", IngredientState.RAW);
        cheeseBurger.addIngredient("Lettuce", IngredientState.CHOPPED);
        cheeseBurger.addIngredient("Tomato", IngredientState.CHOPPED);
        cheeseBurger.addIngredient("Meat", IngredientState.COOKED);

        Recipe deluxeBurger = new Recipe("Deluxe Burger");
        cheeseBurger.addIngredient("Bun", IngredientState.RAW);
        cheeseBurger.addIngredient("Lettuce", IngredientState.CHOPPED);
        cheeseBurger.addIngredient("Meat", IngredientState.COOKED);
        cheeseBurger.addIngredient("Cheese", IngredientState.CHOPPED);
        
        this.availableRecipes.add(classicBurger);
        this.availableRecipes.add(cheeseBurger);
        this.availableRecipes.add(BLT_Burger);
        this.availableRecipes.add(deluxeBurger);
        
    }

    // this is the order loop
    public void update() {
        
        // handle spawning order logic
        spawnTimer++;
        if (spawnTimer >= SPAWN_INTERVAL && activeOrders.size() < 5) {
            spawnNewOrder();
            spawnTimer = 0;
        }

        // handle existing orders logic
        for (int i = 0; i < activeOrders.size(); i++) {
            Order order = activeOrders.get(i);
            order.update(); // Decrease time

            if (order.isExpired()) {
                System.out.println("Order " + order.getRecipe().getName() + " Expired!");

                // Penalty logic (nanti ada variabel score di GamePanel paling)
                // gp.score -= order.getPenalty(); 
                
                activeOrders.remove(i);
                i--; // Adjust index since we removed an element
                
                // Langsung spawn order pengganti jika expired
                spawnNewOrder();
            }
        }
    }

    private void spawnNewOrder() {
        if (this.availableRecipes.isEmpty()) return;

        Random rand = new Random();
        Recipe randomRecipe = this.availableRecipes.get(rand.nextInt(this.availableRecipes.size()));
        
        // Create order with standard values (cth: 60 seconds, 100 points, 50 penalty)
        Order newOrder = new Order(orderIdCounter++, randomRecipe, 60, 100, 50);
        activeOrders.add(newOrder);
        
        System.out.println("New Order: " + randomRecipe.getName());
    }

    // Ni method dipanggil oleh ServingStation saat pemain menaruh piring
    public boolean checkDish(Dish dish) {
        for (int i = 0; i < activeOrders.size(); i++) {
            Order order = activeOrders.get(i);
            
            // Cek apakah isi piring sesuai dengan resep order ini
            if (order.getRecipe().matches(dish)) {
                completeOrder(order, i);
                return true; // return true kalo dishnya bener dan udah completeOrder
            }
        }
        
        // Jika loop selesai dan tidak ada yang cocok
        System.out.println("Wrong Dish! Penalty applied.");
        gp.score -= 10; // Penalty salah kirim
        if (gp.score < 0) {
            gp.score = 0;
        }
        return false; 
    }

    // helper method buat method checkDish()
    private void completeOrder(Order order, int index) {
        System.out.println("Order Completed: " + order.getRecipe().getName());
        
        // nambah Score
        gp.score += order.getReward();
        
        // Tambah Waktu (Opsional, biasanya game overcooked nambah waktu global dikit, gatau sih ngide aja)
        // gp.gameTime += 10;

        // Hapus order dari list
        activeOrders.remove(index);
        
        // Spawn order baru sebagai pengganti
        spawnNewOrder();
    }

    public List<Order> getActiveOrders() {
        return activeOrders;
    }
}
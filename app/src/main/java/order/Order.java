package order;

import object.items.Recipe;

public class Order {
    private int id;
    private Recipe recipe;
    private int totalTime; // in frames (cth: 60 seconds * 60 FPS = 3600)
    private int timeLeft;
    private int reward;
    private int penalty;
    private boolean expired;

    public Order(int id, Recipe recipe, int timeLimitSeconds, int reward, int penalty) {
        this.id = id;
        this.recipe = recipe;
        this.totalTime = timeLimitSeconds * 60; // 60 FPS
        this.timeLeft = this.totalTime;
        this.reward = reward;
        this.penalty = penalty;
        this.expired = false;
    }
    
    // This is the loop logic for a single order
    public void update() {
        if (timeLeft > 0) {
            timeLeft--;
        } else {
            expired = true;
        }
    }

    public boolean isExpired() { return expired; }
    public int getId() { return this.id; }
    public Recipe getRecipe() { return this.recipe; }
    public int getReward() { return this.reward; }
    public int getPenalty() { return this.penalty; }
    
    // Helper for UI bar
    public float getProgress() {
        return (float) timeLeft / totalTime;
    }
}
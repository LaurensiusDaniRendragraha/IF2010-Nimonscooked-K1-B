// package main;

// import java.awt.Color;
// import java.awt.Font;
// import java.awt.Graphics2D;
// import java.util.List;

// import order.Order;

// public class UI {
    
//     GamePanel gp;
//     Font arial_40;

//     public UI(GamePanel gp) {
//         this.gp = gp;

//         this.arial_40 = new Font("Arial", Font.PLAIN, 40)
//     }

//     public void draw(Graphics2D g2) {
        
//         g2.setFont(arial_40);
//         g2.setColor(Color.white);
//         g2.drawString("Number of Order: ", x, y);
//         g2.drawString("Current Order: ", x, y);

//     }

//     public void drawOrders(Graphics2D g2) {
//         List<Order> orders = gp.orderManager.activeOrders;
        
//         int xStart = 10;
//         int yStart = 10;
//         int width = 100;
//         int height = 120;
//         int padding = 10;

//         for (int i = 0; i < orders.size(); i++) {
//             Order o = orders.get(i);
//             int x = xStart + (width + padding) * i;
//             int y = yStart;

//             // Draw Ticket Background
//             g2.setColor(new Color(240, 240, 200)); // Paper color
//             g2.fillRect(x, y, width, height);
//             g2.setColor(Color.BLACK);
//             g2.drawRect(x, y, width, height);

//             // Draw Recipe Name
//             g2.setFont(new Font("Arial", Font.BOLD, 12));
//             g2.drawString(o.recipe.name, x + 5, y + 20);

//             // Draw Timer Bar
//             g2.setColor(Color.GRAY);
//             g2.fillRect(x + 5, y + 30, width - 10, 10);
            
//             // Color changes based on urgency
//             if (o.getProgress() < 0.3) g2.setColor(Color.RED);
//             else g2.setColor(Color.GREEN);
            
//             int barWidth = (int)((width - 10) * o.getProgress());
//             g2.fillRect(x + 5, y + 30, barWidth, 10);

//             // Draw Ingredients (Simplified)
//             g2.setColor(Color.BLACK);
//             int ingY = y + 50;
//             for(String ing : o.recipe.requiredIngredientNames) {
//                 g2.drawString("- " + ing, x + 5, ingY);
//                 ingY += 15;
//             }
//         }
//     }
// }

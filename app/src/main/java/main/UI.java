// package main;

// import java.awt.BasicStroke;
// import java.awt.Color;
// import java.awt.Font;
// import java.awt.Graphics2D;
// import java.util.List;

// import order.Order;

// public class UI {
    
//     GamePanel gp;
//     Font arial_20, arial_12_bold;

//     public UI(GamePanel gp) {
//         this.gp = gp;
//         this.arial_20 = new Font("Arial", Font.BOLD, 20);
//         this.arial_12_bold = new Font("Arial", Font.BOLD, 12);
//     }

//     public void draw(Graphics2D g2) {
        
//         // Area UI dimulai dari kolom ke-14
//         int uiStartX = gp.tileSize * 14; 
        
//         // TAMBAHAN: Background Panel UI
//         g2.setColor(new Color(30, 30, 30)); // Abu-abu gelap
//         g2.fillRect(uiStartX, 0, gp.screenWidth - uiStartX, gp.screenHeight);
        
//         // Garis Pembatas Putih
//         g2.setColor(Color.WHITE);
//         g2.setStroke(new BasicStroke(3));
//         g2.drawLine(uiStartX, 0, uiStartX, gp.screenHeight);

//         // Gambar Header
//         g2.setFont(arial_20);
//         g2.setColor(Color.white);
        
//         // Tampilkan Score & Time di area UI juga biar rapi
//         g2.drawString("Score: " + gp.score, uiStartX + 20, 50);
//         g2.drawString("Time: " + gp.gameTime, uiStartX + 20, 80);

//         g2.drawString("Active Orders (" + gp.orderManager.activeOrders.size() + "/5)", uiStartX + 20, 130);

//         drawOrders(g2, uiStartX);
//     }

//     public void drawOrders(Graphics2D g2, int xStart) {
//         List<Order> orders = gp.orderManager.activeOrders;
        
//         int x = xStart + 20; // Padding kiri dari batas area hitam
//         int yStart = 150;    // Posisi Y awal
//         int width = 220;     // Lebar tiket order
//         int height = 80;     // Tinggi tiket order (dikecilin biar muat banyak)
//         int padding = 10;    // Jarak antar tiket

//         for (int i = 0; i < orders.size(); i++) {
//             Order order = orders.get(i);
//             int y = yStart + (height + padding) * i; // Stack ke bawah (Vertikal)

//             // 1. Gambar Kertas Tiket
//             g2.setColor(new Color(240, 240, 200)); // Warna kertas krem
//             g2.fillRect(x, y, width, height);
            
//             // Border Tiket
//             g2.setColor(Color.BLACK);
//             g2.setStroke(new BasicStroke(2));
//             g2.drawRect(x, y, width, height);

//             // 2. Nama Resep & ID (Posisi Order)
//             g2.setFont(arial_12_bold);
//             g2.setColor(Color.BLACK);
//             // Menampilkan urutan (i+1) sebagai "Posisi Order"
//             g2.drawString("#" + (i+1) + " " + order.getRecipe().getName(), x + 10, y + 20);

//             // 3. Timer Bar
//             // Background bar
//             g2.setColor(Color.GRAY);
//             g2.fillRect(x + 10, y + 30, width - 20, 8);
            
//             // Progress bar (Warna berubah sesuai urgensi)
//             if (order.getProgress() < 0.25) g2.setColor(new Color(255, 60, 60)); // Merah kritis
//             else if (order.getProgress() < 0.5) g2.setColor(Color.ORANGE);
//             else g2.setColor(new Color(0, 180, 0)); // Hijau aman
            
//             int barWidth = (int)((width - 20) * order.getProgress());
//             g2.fillRect(x + 10, y + 30, barWidth, 8);

//             // 4. Ingredients List (Dibuat simple ke samping atau bawah dikit)
//             g2.setColor(Color.DARK_GRAY);
//             g2.setFont(new Font("Arial", Font.PLAIN, 10));
            
//             String ingredients = "";
//             for(String ing : order.getRecipe().getRequiredIngredientNames()) {
//                 ingredients += ing + ", ";
//             }
//             // Hapus koma terakhir
//             if (ingredients.length() > 2) {
//                 ingredients = ingredients.substring(0, ingredients.length() - 2);
//             }
            
//             g2.drawString(ingredients, x + 10, y + 55);
            
//             // 5. Reward Info
//             g2.setColor(new Color(0, 100, 0));
//             g2.drawString("Reward: " + order.getReward(), x + 10, y + 70);
//         }
//     }
// }

package main;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

import order.Order;

public class UI {
    
    GamePanel gp;
    Font arial_20, arial_12_bold, arial_40, arial_80_bold;
    
    // MENU NAVIGATION
    public int commandNum = 0; // 0: New Game, 1: Quit

    public UI(GamePanel gp) {
        this.gp = gp;
        this.arial_20 = new Font("Arial", Font.BOLD, 20);
        this.arial_12_bold = new Font("Arial", Font.BOLD, 12);
        this.arial_40 = new Font("Arial", Font.BOLD, 40);
        this.arial_80_bold = new Font("Arial", Font.BOLD, 80);
    }

    public void draw(Graphics2D g2) {
        
        // 1. TITLE STATE
        if (gp.gameState == gp.titleState) {
            drawTitleScreen(g2);
        }
        // 2. PLAY STATE
        else if (gp.gameState == gp.playState) {
            drawHUD(g2);
        }
        // 3. PAUSE STATE
        else if (gp.gameState == gp.pauseState) {
            drawHUD(g2); // Tetap gambar HUD di belakang
            drawPauseScreen(g2);
        }
        // 4. GAME OVER STATE
        else if (gp.gameState == gp.gameOverState) {
            drawHUD(g2); // Opsional, biar background ga kosong
            drawGameOverScreen(g2);
        }
    }

    // --- TITLE SCREEN ---
    public void drawTitleScreen(Graphics2D g2) {
        // Background Color
        g2.setColor(new Color(70, 120, 80)); // Hijau tua estetik
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        // Title Name
        g2.setFont(arial_80_bold);
        String text = "NIMONSCOOKED ⁶⁷";
        int x = getXforCenteredText(text, g2);
        int y = gp.tileSize * 3;

        // Shadow Text
        g2.setColor(Color.black);
        g2.drawString(text, x + 5, y + 5);
        // Main Text
        g2.setColor(Color.white);
        g2.drawString(text, x, y);

        // Chef Image (Icon di tengah)
        x = gp.screenWidth / 2 - (gp.tileSize * 2) / 2;
        y += gp.tileSize * 2;
        g2.drawImage(gp.chefUI.downIdle, x, y, gp.tileSize * 2, gp.tileSize * 2, null);

        // MENU OPTIONS
        g2.setFont(arial_40);
        
        // Option 0: NEW GAME
        text = "NEW GAME";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize * 3.5;
        g2.drawString(text, x, y);
        if (commandNum == 0) {
            g2.drawString(">", x - gp.tileSize, y);
        }

        // Option 1: QUIT
        text = "QUIT";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize;
        g2.drawString(text, x, y);
        if (commandNum == 1) {
            g2.drawString(">", x - gp.tileSize, y);
        }
    }

    // --- HUD (GAMEPLAY) ---
    public void drawHUD(Graphics2D g2) {
        // Area UI dimulai dari kolom ke-14
        int uiStartX = gp.tileSize * 14; 
        
        // Background Panel UI
        g2.setColor(new Color(30, 30, 30)); 
        g2.fillRect(uiStartX, 0, gp.screenWidth - uiStartX, gp.screenHeight);
        
        // Garis Pembatas
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3));
        g2.drawLine(uiStartX, 0, uiStartX, gp.screenHeight);

        // Header Info
        g2.setFont(arial_20);
        g2.setColor(Color.white);
        
        g2.drawString("Score: " + gp.score, uiStartX + 20, 50);
        
        // Format Time (MM:SS)
        int minutes = gp.gameTime / 60;
        int seconds = gp.gameTime % 60;
        String timeFormatted = String.format("%02d:%02d", minutes, seconds);
        g2.drawString("Time: " + timeFormatted, uiStartX + 20, 80);

        g2.drawString("Orders (" + gp.orderManager.activeOrders.size() + "/5)", uiStartX + 20, 130);

        drawOrders(g2, uiStartX);
    }

    public void drawOrders(Graphics2D g2, int xStart) {
        List<Order> orders = gp.orderManager.activeOrders;
        
        int x = xStart + 20; 
        int yStart = 150;    
        int width = 220;     
        int height = 80;     
        int padding = 10;    

        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            int y = yStart + (height + padding) * i; 

            // Kertas Tiket
            g2.setColor(new Color(240, 240, 200)); 
            g2.fillRect(x, y, width, height);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(x, y, width, height);

            // Nama Resep
            g2.setFont(arial_12_bold);
            g2.setColor(Color.BLACK);
            g2.drawString("#" + (i+1) + " " + order.getRecipe().getName(), x + 10, y + 20);

            // Timer Bar
            g2.setColor(Color.GRAY);
            g2.fillRect(x + 10, y + 30, width - 20, 8);
            
            if (order.getProgress() < 0.25) g2.setColor(new Color(255, 60, 60)); 
            else if (order.getProgress() < 0.5) g2.setColor(Color.ORANGE);
            else g2.setColor(new Color(0, 180, 0)); 
            
            int barWidth = (int)((width - 20) * order.getProgress());
            g2.fillRect(x + 10, y + 30, barWidth, 8);

            // Ingredients
            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            String ingredients = "";
            for(String ing : order.getRecipe().getRequiredIngredientNames()) {
                ingredients += ing + ", ";
            }
            if (ingredients.length() > 2) ingredients = ingredients.substring(0, ingredients.length() - 2);
            g2.drawString(ingredients, x + 10, y + 55);
            
            // Reward
            g2.setColor(new Color(0, 100, 0));
            g2.drawString("Reward: " + order.getReward(), x + 10, y + 70);
        }
    }

    // --- PAUSE SCREEN ---
    public void drawPauseScreen(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 150)); // Overlay gelap transparan
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        g2.setFont(arial_80_bold);
        g2.setColor(Color.white);
        String text = "PAUSED";
        int x = getXforCenteredText(text, g2);
        int y = gp.screenHeight / 2;
        g2.drawString(text, x, y);
    }

    // --- GAME OVER SCREEN ---
    public void drawGameOverScreen(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 200)); // Overlay lebih gelap
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int x;
        int y;
        String text;

        g2.setFont(arial_80_bold);
        g2.setColor(Color.white);
        
        text = "GAME OVER";
        x = getXforCenteredText(text, g2);
        y = gp.screenHeight / 2 - (gp.tileSize * 2);
        g2.drawString(text, x, y);

        // Final Score
        g2.setFont(arial_40);
        text = "Final Score: " + gp.score;
        x = getXforCenteredText(text, g2);
        y += gp.tileSize * 2;
        g2.drawString(text, x, y);

        // Instruction
        g2.setFont(arial_20);
        text = "Press Enter to Return to Title";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize * 2;
        g2.drawString(text, x, y);
    }

    // Helper Method untuk menengahkan text
    public int getXforCenteredText(String text, Graphics2D g2) {
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = gp.screenWidth / 2 - length / 2;
        return x;
    }
}
package main;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage; // Import ini
import java.io.IOException; // Import ini
import java.util.List;

import javax.imageio.ImageIO; // Import ini

import entity.chef.Chef;
import order.Order;

public class UI {
    
    GamePanel gp;
    Font arial_20, arial_12_bold, arial_40, arial_80_bold;
    BufferedImage titleImage;
    
    // MENU NAVIGATION
    public int commandNum = 0; 

    public UI(GamePanel gp) {
        this.gp = gp;
        this.arial_20 = new Font("Arial", Font.BOLD, 20);
        this.arial_12_bold = new Font("Arial", Font.BOLD, 12);
        this.arial_40 = new Font("Arial", Font.BOLD, 40);
        this.arial_80_bold = new Font("Arial", Font.BOLD, 80);

        try {
            titleImage = ImageIO.read(getClass().getResourceAsStream("/asset/title_screen.png"));
        } catch (IOException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.out.println("Image Title Screen tidak ditemukan!");
        }
    }

    public void draw(Graphics2D g2) {
        
        if (gp.gameState == gp.titleState) {
            drawTitleScreen(g2);
        }
        else if (gp.gameState == gp.stageSelectState) {
            drawStageSelectScreen(g2);
        }
        else if (gp.gameState == gp.howToPlayState) {
            drawHowToPlayScreen(g2);
        }
        else if (gp.gameState == gp.playState) {
            drawHUD(g2);
            drawNotification(g2);
        }
        else if (gp.gameState == gp.pauseState) {
            drawHUD(g2); 
            drawPauseScreen(g2);
        }
        else if (gp.gameState == gp.resultState) {
            drawHUD(g2); 
            drawResultScreen(g2);
        }
    }

    // --- TITLE SCREEN ---
    public void drawTitleScreen(Graphics2D g2) {
        
        // 1. GAMBAR BACKGROUND IMAGE
        if (titleImage != null) {
            // Gambar memenuhi layar
            g2.drawImage(titleImage, 0, 0, gp.screenWidth, gp.screenHeight, null);
        } else {
            // Fallback jika gambar tidak ada (Warna Hijau Tua)
            g2.setColor(new Color(70, 120, 80)); 
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }

        int y = gp.tileSize * 3; 

        // 3. GAMBAR CHEF ICON (Opsional)
        // Tetap ditampilkan sebagai hiasan di tengah
        int x = gp.screenWidth / 2 - (gp.tileSize * 2) / 2;
        y += gp.tileSize * 2;
        g2.drawImage(gp.chefUI.downIdle, x, y, gp.tileSize * 2, gp.tileSize * 2, null);

        // 4. MENU OPTIONS
        g2.setFont(arial_40);
        String text;
        
        // 0: START GAME
        text = "START GAME";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize * 3.5;
        
        // Outline hitam untuk text menu agar terbaca di atas gambar
        g2.setColor(Color.BLACK);
        g2.drawString(text, x+2, y+2); 
        
        g2.setColor(Color.WHITE);
        g2.drawString(text, x, y);
        if (commandNum == 0) {
            g2.drawString(">", x - gp.tileSize, y);
        }

        // 1: HOW TO PLAY
        text = "HOW TO PLAY";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize;
        
        g2.setColor(Color.BLACK); g2.drawString(text, x+2, y+2); // Shadow
        g2.setColor(Color.WHITE); g2.drawString(text, x, y);
        if (commandNum == 1) {
            g2.drawString(">", x - gp.tileSize, y);
        }

        // 2: QUIT
        text = "QUIT";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize;
        
        g2.setColor(Color.BLACK); g2.drawString(text, x+2, y+2); // Shadow
        g2.setColor(Color.WHITE); g2.drawString(text, x, y);
        if (commandNum == 2) {
            g2.drawString(">", x - gp.tileSize, y);
        }
    }

    // --- HOW TO PLAY SCREEN ---
    public void drawHowToPlayScreen(Graphics2D g2) {
        g2.setColor(new Color(50, 50, 50));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        g2.setColor(Color.white);
        g2.setFont(arial_40);
        String text = "HOW TO PLAY";
        int x = getXforCenteredText(text, g2);
        int y = gp.tileSize * 2;
        g2.drawString(text, x, y);

        g2.setFont(arial_20);
        y += gp.tileSize * 2;
        g2.drawString("WASD - Move Chef", 100, y); y += 40;
        g2.drawString("ENTER - Interact / Drop Item / Pick Up Item", 100, y); y += 40;
        g2.drawString("Q - Throw Item", 100, y); y += 40;
        g2.drawString("V - Chop / Wash", 100, y); y += 40;
        g2.drawString("B - Switch Chef", 100, y); y += 40;
        g2.drawString("SPACE - Dash", 100, y); y += 60;

        g2.drawString("Goal: Serve orders before time runs out!", 100, y); y += 40;
        g2.drawString("Avoid failing 3 orders in a row!", 100, y);

        g2.setFont(arial_12_bold);
        g2.drawString("Press ENTER or ESC to Back", 100, gp.screenHeight - 50);
    }

        // --- STAGE SELECT SCREEN ---
    public void drawStageSelectScreen(Graphics2D g2) {
        g2.setColor(new Color(255, 222, 60)); 
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        g2.setFont(arial_80_bold);
        g2.setColor(Color.BLACK);
        String text = "SELECT DIFFICULTY";
        int x = getXforCenteredText(text, g2);
        int y = gp.tileSize * 3;
        g2.drawString(text, x, y);

        g2.setFont(arial_40);
        
        // EASY
        text = "EASY (Target: 150)";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize * 3;
        g2.drawString(text, x, y);
        if (commandNum == 0) g2.drawString(">", x - gp.tileSize, y);

        // MEDIUM
        text = "MEDIUM (Target: 300)";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize + 20;
        g2.drawString(text, x, y);
        if (commandNum == 1) g2.drawString(">", x - gp.tileSize, y);

        // HARD
        text = "HARD (Target: 500)";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize + 20;
        g2.drawString(text, x, y);
        if (commandNum == 2) g2.drawString(">", x - gp.tileSize, y);

        g2.setFont(arial_20);
        g2.drawString("Press ESC to Back", 50, gp.screenHeight - 50);
    }

    // --- NOTIFICATION OVERLAY ---
    public void drawNotification(Graphics2D g2) {
        if (gp.notificationCounter > 0) {
            g2.setFont(arial_40);
            g2.setColor(gp.notificationColor);
            
            String text = gp.notificationMessage;
            int x = getXforCenteredText(text, g2);
            int y = gp.screenHeight - (gp.tileSize * 2); // Di tengah bawah

            // Shadow effect
            g2.setColor(Color.BLACK);
            g2.drawString(text, x + 2, y + 2);
            
            g2.setColor(gp.notificationColor);
            g2.drawString(text, x, y);
        }
    }

    // --- RESULT SCREEN (WIN/LOSE) ---
    public void drawResultScreen(Graphics2D g2) {
        // Background Overlay
        g2.setColor(new Color(0, 0, 0, 220)); 
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int x;
        int y = gp.tileSize * 3;
        String text;

        // 1. STATUS HEADER
        g2.setFont(arial_80_bold);
        if (gp.isStagePassed) {
            g2.setColor(Color.GREEN);
            text = "STAGE CLEARED!";
        } else {
            g2.setColor(Color.RED);
            text = "STAGE FAILED";
        }
        x = getXforCenteredText(text, g2);
        g2.drawString(text, x, y);

        // 2. REASON (If Failed)
        if (!gp.isStagePassed) {
            g2.setFont(arial_20);
            g2.setColor(Color.WHITE);
            text = "(" + gp.failReason + ")";
            x = getXforCenteredText(text, g2);
            g2.drawString(text, x, y + 40);
        }

        // 3. STATISTICS
        y += gp.tileSize * 3;
        g2.setFont(arial_40);
        g2.setColor(Color.WHITE);

        // Score
        text = "Final Score: " + gp.score + " / " + gp.targetScore;
        x = getXforCenteredText(text, g2);
        g2.drawString(text, x, y);
        
        // Orders
        y += 50;
        g2.setFont(arial_20);
        text = "Successful Orders: " + gp.successfulOrders;
        x = getXforCenteredText(text, g2);
        g2.drawString(text, x, y);

        y += 30;
        text = "Failed Orders: " + gp.failedOrders;
        x = getXforCenteredText(text, g2);
        g2.drawString(text, x, y);

        // 4. NAVIGATION
        y += gp.tileSize * 3;
        g2.setFont(arial_20);
        g2.setColor(Color.YELLOW);
        
        text = "Press ENTER to Retry";
        x = getXforCenteredText(text, g2);
        g2.drawString(text, x, y);

        y += 30;
        text = "Press ESC to Main Menu";
        x = getXforCenteredText(text, g2);
        g2.drawString(text, x, y);
    }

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
        g2.setFont(arial_12_bold);
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("Target: " + gp.targetScore, uiStartX + 20, 65);
        
        // Format Time (MM:SS)
        g2.setFont(arial_20);
        g2.setColor(Color.white);
        int minutes = gp.gameTime / 60;
        int seconds = gp.gameTime % 60;
        String timeFormatted = String.format("%02d:%02d", minutes, seconds);
        g2.drawString("Time: " + timeFormatted, uiStartX + 20, 95);

        // Failed Streak Indicator
        g2.setFont(arial_12_bold);
        if (gp.consecutiveFailedOrders > 0) {
            g2.setColor(Color.RED);
            g2.drawString("Danger! Fail Streak: " + gp.consecutiveFailedOrders + "/3", uiStartX + 20, 115);
        }

        g2.setColor(Color.white);
        g2.setFont(arial_20);
        g2.drawString("Orders (" + gp.orderManager.activeOrders.size() + "/5)", uiStartX + 20, 145);

        drawOrders(g2, uiStartX);

        drawInventory(g2);
    }

    public void drawInventory(Graphics2D g2) {
        int frameX = gp.tileSize / 2; 
        int frameY = gp.screenHeight - (gp.tileSize * 3); 
        int frameWidth = gp.tileSize * 3;
        int frameHeight = gp.tileSize * 2 + 20;

        // 1. Background Box
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRoundRect(frameX, frameY, frameWidth, frameHeight, 20, 20);
        
        // 2. Border Putih
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(frameX, frameY, frameWidth, frameHeight, 20, 20);

        // 3. Label "HAND"
        g2.setFont(arial_12_bold);
        g2.setColor(Color.LIGHT_GRAY);
        
        String chefName = (gp.activeChefIndex == 0) ? "CHEF A" : "CHEF B";
        g2.drawString("HAND (" + chefName + ")", frameX + 15, frameY + 20);

        // 4. Cek Item di Tangan Chef YANG SEDANG AKTIF
        Chef activeChef;
        if (gp.activeChefIndex == 0) {
            activeChef = gp.chef1;
        } else {
            activeChef = gp.chef2;
        }

        if (activeChef.heldItem != null) {
            // A. Gambar Item
            if (activeChef.heldItem.image != null) {
                int imgSize = gp.tileSize + 10; 
                int imgX = frameX + (frameWidth / 2) - (imgSize / 2);
                int imgY = frameY + 25;
                
                g2.drawImage(activeChef.heldItem.image, imgX, imgY, imgSize, imgSize, null);
            }

            // B. Nama Item
            g2.setColor(Color.WHITE);
            g2.setFont(arial_12_bold);
            String itemName = activeChef.heldItem.name;
            
            int textWidth = (int)g2.getFontMetrics().getStringBounds(itemName, g2).getWidth();
            int textX = frameX + (frameWidth / 2) - (textWidth / 2);
            
            g2.drawString(itemName, textX, frameY + frameHeight - 15);
        } else {
            // Jika Tangan Kosong
            g2.setColor(Color.GRAY);
            String text = "Empty";
            int textWidth = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
            int textX = frameX + (frameWidth / 2) - (textWidth / 2);
            g2.drawString(text, textX, frameY + (frameHeight / 2) + 10);
        }
    }

    public void drawOrders(Graphics2D g2, int xStart) {
        List<Order> orders = gp.orderManager.activeOrders;
        
        int x = xStart + 20; 
        int yStart = 160;    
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

    public void drawPauseScreen(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 150)); 
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        g2.setFont(arial_80_bold);
        g2.setColor(Color.white);
        String text = "PAUSED";
        int x = getXforCenteredText(text, g2);
        int y = gp.screenHeight / 2 - 50;
        g2.drawString(text, x, y);

        // --- PAUSE MENU OPTIONS ---
        g2.setFont(arial_40);

        // Option 0: RESUME
        text = "RESUME";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize * 3;
        g2.drawString(text, x, y);
        if (commandNum == 0) {
            g2.drawString(">", x - gp.tileSize, y);
        }

        // Option 1: QUIT TO TITLE
        text = "QUIT TO TITLE";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize + 20;
        g2.drawString(text, x, y);
        if (commandNum == 1) {
            g2.drawString(">", x - gp.tileSize, y);
        }
    }

    public int getXforCenteredText(String text, Graphics2D g2) {
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = gp.screenWidth / 2 - length / 2;
        return x;
    }
}
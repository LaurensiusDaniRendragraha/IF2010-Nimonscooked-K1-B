package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class InputHandler implements KeyListener{

    GamePanel gp; 
    public boolean upPressed, downPressed, leftPressed, rightPressed, enterPressed, spacePressed, qPressed, bPressed, vPressed;;

    public InputHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        
        int code = e.getKeyCode();

        // --- TITLE STATE ---
        if (gp.gameState == gp.titleState) {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.commandNum--;
                if (gp.ui.commandNum < 0) gp.ui.commandNum = 2; 
            }
            
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.commandNum++;
                if (gp.ui.commandNum > 2) gp.ui.commandNum = 0; 
            }
            
            if (code == KeyEvent.VK_ENTER) {
                if (gp.ui.commandNum == 0) { 
                    gp.gameState = gp.stageSelectState; 
                    gp.ui.commandNum = 0; 
                }
                else if (gp.ui.commandNum == 1) {
                    gp.gameState = gp.howToPlayState;
                }
                else if (gp.ui.commandNum == 2) {
                    System.exit(0);
                }
            }
        }
        
        else if (gp.gameState == gp.stageSelectState) {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.commandNum--;
                if (gp.ui.commandNum < 0) gp.ui.commandNum = 2;
            }
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.commandNum++;
                if (gp.ui.commandNum > 2) gp.ui.commandNum = 0;
            }
            if (code == KeyEvent.VK_ENTER) {
                // Set Difficulty & Start Game
                gp.currentDifficulty = gp.ui.commandNum;
                
                // Set Target Score
                if (gp.currentDifficulty == 0) gp.targetScore = 150; 
                else if (gp.currentDifficulty == 1) gp.targetScore = 300; 
                else gp.targetScore = 500; 

                gp.gameState = gp.playState; // MASUK KE GAMEPLAY
                gp.stopMusic();
                gp.playMusic(0); // GAMEPLAY MUSIC
                gp.orderManager.start();     // START ORDER
            }
            if (code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.titleState;
                gp.ui.commandNum = 0;
            }
        }
        
        // --- HOW TO PLAY STATE ---
        else if (gp.gameState == gp.howToPlayState) {
            if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.titleState;
            }
        }

        // --- PLAY STATE ---
        else if (gp.gameState == gp.playState) {
            switch (code) {
                case KeyEvent.VK_W: upPressed = true; break; 
                case KeyEvent.VK_S: downPressed = true; break; 
                case KeyEvent.VK_A: leftPressed = true; break; 
                case KeyEvent.VK_D: rightPressed = true; break; 
                case KeyEvent.VK_ENTER: enterPressed = true; break; 
                case KeyEvent.VK_SPACE: spacePressed = true; break; 
                case KeyEvent.VK_Q: qPressed = true; break; 
                case KeyEvent.VK_B: bPressed = true; break; 
                case KeyEvent.VK_V: vPressed = true; break;
                
                case KeyEvent.VK_P: 
                case KeyEvent.VK_ESCAPE:
                    gp.gameState = gp.pauseState; 
                    gp.ui.commandNum = 0; // Reset cursor ke "Resume"
                    break;
            }
        }

        // --- PAUSE STATE ---
        else if (gp.gameState == gp.pauseState) {
            
            // Navigasi Menu Pause
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.commandNum--;
                if (gp.ui.commandNum < 0) gp.ui.commandNum = 1;
            }
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.commandNum++;
                if (gp.ui.commandNum > 1) gp.ui.commandNum = 0;
            }

            // Eksekusi Pilihan
            if (code == KeyEvent.VK_ENTER) {
                if (gp.ui.commandNum == 0) { // RESUME
                    gp.gameState = gp.playState;
                }
                else if (gp.ui.commandNum == 1) { // QUIT TO TITLE
                    gp.gameState = gp.titleState;
                    gp.resetGame(); // Reset semua progress saat quit
                    gp.playMusic(8); // TITLE MUSIC
                    gp.ui.commandNum = 0;
                    // Reset cursor title screen
                }
            }
            // Shortcut: ESC untuk Resume langsung
            if (code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.playState; 
            }
        }

        // --- RESULT STATE (WIN/LOSE) ---
        else if (gp.gameState == gp.resultState) {
            
            if (code == KeyEvent.VK_ENTER) {
                // RETRY
                gp.resetGame();
                gp.gameState = gp.playState;
                gp.playMusic(0); // GAMEPLAY MUSIC
                gp.orderManager.start();
            }
            if (code == KeyEvent.VK_ESCAPE) {
                // BACK TO MENU
                gp.resetGame();
                gp.gameState = gp.titleState;
                gp.playMusic(8); // TITLE MUSIC
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        
        switch (code) {
            case KeyEvent.VK_W: upPressed = false; break;
            case KeyEvent.VK_S: downPressed = false; break;
            case KeyEvent.VK_A: leftPressed = false; break;
            case KeyEvent.VK_D: rightPressed = false; break;
            case KeyEvent.VK_ENTER: enterPressed = false; break;
            case KeyEvent.VK_SPACE: spacePressed = false; break;
            case KeyEvent.VK_Q: qPressed = false; break;
            case KeyEvent.VK_B: bPressed = false; break;
            case KeyEvent.VK_V: vPressed = false; break;
        }
    }
}
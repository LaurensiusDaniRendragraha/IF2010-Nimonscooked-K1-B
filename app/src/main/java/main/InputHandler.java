// Class ini basically yang nge handlu semua input dari keyboard 
// WASD dan lain lain nanti

package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class InputHandler implements KeyListener{

    GamePanel gp; // Butuh referensi ke GamePanel untuk cek state
    public boolean upPressed, downPressed, leftPressed, rightPressed, enterPressed, spacePressed, qPressed, bPressed, vPressed;;

    public InputHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        
        int code = e.getKeyCode();

        // --- TITLE STATE ---
        if (gp.gameState == gp.titleState) {
            
            // Navigasi Menu (Naik/Turun)
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.commandNum--;
                if (gp.ui.commandNum < 0) {
                    gp.ui.commandNum = 1; // Loop ke bawah (Quit)
                }
            }
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.commandNum++;
                if (gp.ui.commandNum > 1) {
                    gp.ui.commandNum = 0; // Loop ke atas (New Game)
                }
            }

            // Eksekusi Pilihan
            if (code == KeyEvent.VK_ENTER) {
                if (gp.ui.commandNum == 0) {
                    // NEW GAME
                    gp.gameState = gp.playState; 

                    // Karena thread dimatikan saat Game Over, kita harus nyalakan lagi.
                    gp.orderManager.start(); 

                    // gp.playMusic(1); // Uncomment jika ada lagu gameplay
                }
                if (gp.ui.commandNum == 1) {
                    // QUIT
                    System.exit(0);
                }
            }
        }

        // --- PLAY STATE ---
        else if (gp.gameState == gp.playState) {
            switch (code) {
                case KeyEvent.VK_W: upPressed = true; break; // UP CHEF MOVEMENT
                case KeyEvent.VK_S: downPressed = true; break; // DOWN CHEF MOVEMENT
                case KeyEvent.VK_A: leftPressed = true; break; // LEFT CHEF MOVEMENT
                case KeyEvent.VK_D: rightPressed = true; break; // RIGHT CHEF MOVEMENT
                case KeyEvent.VK_ENTER: enterPressed = true; break; // INTERACT WITH STATION N ITEMS
                case KeyEvent.VK_SPACE: spacePressed = true; break; // DASH IF COMBINED WITH WASD
                case KeyEvent.VK_Q: qPressed = true; break; // DROP ITEM (INGREDIENT, KITCHEN UTENSIL)
                case KeyEvent.VK_B: bPressed = true; break; // SWITCH CHEF
                case KeyEvent.VK_V: vPressed = true; break;
                
                // PAUSE GAME
                case KeyEvent.VK_P: 
                case KeyEvent.VK_ESCAPE:
                    gp.gameState = gp.pauseState; 
                    break;
            }
        }

        // --- PAUSE STATE ---
        else if (gp.gameState == gp.pauseState) {
            if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.playState; // Resume Game
            }
        }

        // --- GAME OVER STATE ---
        else if (gp.gameState == gp.gameOverState) {
            if (code == KeyEvent.VK_ENTER) {
                // 1. Reset semua variabel game
                gp.resetGame();
                
                // 2. Kembali ke Title Screen
                gp.gameState = gp.titleState;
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
            // case KeyEvent.VK_C: enterPressed = false; break;
            case KeyEvent.VK_SPACE: spacePressed = false; break;
            case KeyEvent.VK_Q: qPressed = false; break;
            case KeyEvent.VK_B: bPressed = false; break;
            case KeyEvent.VK_V: vPressed = false; break;
        }
    }
    
}
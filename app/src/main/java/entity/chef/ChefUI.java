package entity.chef;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

import entity.Entity;
import main.GamePanel;
import main.InputHandler;

public class ChefUI extends Entity {

    InputHandler inputH;
    Chef chef; // Referensi ke Logic Chef

    // STATUS AKTIF
    public boolean isActive = false;

    int standCounter = 0;

    private long lastDashTime = 0;
    private final long DASH_COOLDOWN = 1000; // 1 Detik dalam miliseconds
    private boolean isDashingAnim = false;
    private int dashAnimCounter = 0;

    public ChefUI(GamePanel gp, InputHandler inputH, Chef chef, int startingX, int startingY) {
        super(gp);
        this.inputH = inputH;
        this.chef = chef; // Sambungkan UI dengan Logic



        // Hitbox Chef
        solidArea = new Rectangle();
        solidArea.x = 8;
        solidArea.y = 16;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 42;
        solidArea.height = 44;
        
        setDefaultValues(startingX, startingY);
        getChefImage();
    }

    public void setDefaultValues(int startingX, int startingY) {
        
        super.x = startingX;
        super.y = startingY;
        super.speed = 4;
        super.direction = "down";
    }

    public void getChefImage() {
        try {
            super.upIdle = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_up_idle.png"));
            super.up1 = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_up_walk1.png"));
            super.up2 = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_up_walk2.png"));
            super.downIdle = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_down_idle.png"));
            super.down1 = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_down_walk1.png"));
            super.down2 = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_down_walk2.png"));
            super.leftIdle = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_left_idle.png"));
            super.left1 = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_left_walk1.png"));
            super.left2 = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_left_walk2.png"));
            super.rightIdle = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_right_idle.png"));
            super.right1 = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_right_walk1.png"));
            super.right2 = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_right_walk2.png"));

            // chef dashing
            super.upDash = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_up_dash2.png"));
            super.downDash = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_down_dash.png"));
            super.leftDash = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_left_dash2.png"));
            super.rightDash = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_right_dash2.png"));

            // LOAD IMAGE HOLDING (Tangan Diangkat)
            // super.upHold    = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_up_hold.png"));
            // super.downHold  = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_down_hold.png"));
            // super.leftHold  = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_left_hold.png"));
            // super.rightHold = ImageIO.read(getClass().getResourceAsStream("/asset/chefAsset/chef_right_hold.png"));
            
            // chef holding utensil (plate or frying pan)

            // chef holding utensil + ingredient/dish

            // chef holding ingredient
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void update() {

        // 2. JIKA TIDAK AKTIF
        // Chef diam di tempat, tidak terima input
        if (!isActive) {
            return;
        }

        // 3. MOVEMENT LOGIC & DASH LOGIC
        if (isDashingAnim) {
            dashAnimCounter++;
            // Animasi dash berlangsung selama 15 frame (sekitar 0.25 detik di 60FPS)
            if (dashAnimCounter > 15) {
                isDashingAnim = false;
                dashAnimCounter = 0;
            }
        }

        if (inputH.upPressed || inputH.downPressed || inputH.leftPressed || inputH.rightPressed) {

            if (chef.isBusy) {
                chef.isBusy = false;
            }
            
            // Tentukan arah
            if (inputH.upPressed) direction = "up";
            else if (inputH.downPressed) direction = "down";
            else if (inputH.leftPressed) direction = "left";
            else if (inputH.rightPressed) direction = "right";

             // --- LOGIKA DASH ---
            int currentSpeed = speed;
            
            // Cek Input Space + Cooldown
            if (inputH.spacePressed) {
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastDashTime >= DASH_COOLDOWN) {
                    // Dash Aktif!
                    // Kita ubah speed sementara menjadi sangat cepat untuk 1 frame (instant move)
                    // 2 Tile = 48 * 2 = 96 pixel.
                    currentSpeed = gp.tileSize * 1; 
                    lastDashTime = currentTime;

                    isDashingAnim = true;
                    dashAnimCounter = 0;
                    System.out.println("DASH!");
                }
            }
            
            // Check Tile Collision
            collisionOn = false;

            // Kita manipulasi speed entity sebentar untuk pengecekan collision dash
            int originalSpeed = this.speed;
            this.speed = currentSpeed; // Gunakan speed dash jika aktif

            gp.cChecker.checkTile(this);

            // Check Object Collision (Hanya untuk stop movement)
            // Kita simpan index object di depan untuk interaksi nanti
            gp.cChecker.checkStation(this, true);
            gp.cChecker.checkEntity(this, gp.chefUIs);
            gp.cChecker.checkItem(this);

            // Move if no collision
            if (!collisionOn) {
                switch (direction) {
                    case "up": y -= speed; break;
                    case "down": y += speed; break;
                    case "left": x -= speed; break;
                    case "right": x += speed; break;
                }
            } else {
                // --- LOGIKA DASH MENTOK TEMBOK (SMART DASH) ---
                // Jika Dash menabrak tembok, cari jarak terjauh yang masih aman
                if (currentSpeed > originalSpeed) {
                    
                    // Loop mundur dari jarak dash penuh (currentSpeed) sampai 1 pixel
                    for (int safeDist = currentSpeed - 1; safeDist > 0; safeDist--) {
                        
                        this.speed = safeDist; // Coba jarak yang lebih pendek
                        collisionOn = false;   // Reset status collision
                        
                        // Cek collision dengan jarak baru
                        gp.cChecker.checkTile(this);
                        gp.cChecker.checkStation(this, true);
                        gp.cChecker.checkEntity(this, gp.chefUIs);
                        gp.cChecker.checkItem(this);
                        
                        // Jika jarak ini aman (tidak nabrak)
                        if (!collisionOn) {
                            // Gerakkan player sejauh safeDist
                            switch (direction) {
                                case "up": y -= safeDist; break;
                                case "down": y += safeDist; break;
                                case "left": x -= safeDist; break;
                                case "right": x += safeDist; break;
                            }
                            // System.out.println("Dash limited to: " + safeDist + " pixels");
                            break; // Stop loop karena sudah bergerak
                        }
                    }
                }
            }

            // Kembalikan speed ke semula
            this.speed = originalSpeed;

            // Animation Jalan Biasa (Hanya jalan jika tidak sedang dash)
            if (!isDashingAnim) {
                spriteCounter++;
                if (spriteCounter > 15) {
                    if (spriteNum == 2) spriteNum = 3;
                    else spriteNum = 2;
                    spriteCounter = 0;
                }
            }
        } else {
            standCounter++;
            if (standCounter == 35) {
                spriteNum = 1;
                standCounter = 0;
            }
        }

        // 4. INTERACTION LOGIC (PICKUP / DROP)
        // Cek object di depan chef
        int objIndex = gp.cChecker.checkStation(this, true);
        // Jika tombol Enter ditekan, panggil logic di class Chef
        if (inputH.enterPressed) { 
            // Kirim posisi (x, y) dan arah (direction) ChefUI ke Logic
            chef.interact(objIndex, this.x, this.y, this.direction); 
            inputH.enterPressed = false; // Reset agar tidak spamming
        }

        // 5. THROW LOGIC (LEMPAR)
        if (inputH.qPressed) {
            // Panggil logic lempar di Chef, kirim arah hadap ChefUI
            chef.throwItem(this.direction, this.x, this.y);
            inputH.qPressed = false; // Reset
        }

        if (inputH.vPressed) {
            // Panggil method baru khusus Action (Cutting/Washing)
            chef.performAction(objIndex);
            inputH.vPressed = false; 
        }
    }

    public void draw(Graphics2D g2) {
        BufferedImage image = null;

        // CEK APAKAH CHEF BAWA ITEM?
        // boolean isHolding = (chef.heldItem != null);

        // LOGIKA PEMILIHAN GAMBAR
        // Prioritas 1: Jika sedang Dash, pakai gambar Dash
        if (isDashingAnim) {
            switch (direction) {
                case "up": image = upDash; break;
                case "down": image = downDash; break;
                case "left": image = leftDash; break;
                case "right": image = rightDash; break;
            }
        } 
        // Prioritas 2: Jika tidak Dash, pakai animasi jalan biasa
        else {
            switch (direction) {
            case "up":
                // if (isHolding) {
                //     image = upHold; // Pakai gambar tangan diangkat
                // } else {
                    if (spriteNum == 1) image = upIdle;
                    if (spriteNum == 2) image = up1;
                    if (spriteNum == 3) image = up2;
                // }
                break;
            case "down":
                // if (isHolding) {
                //     image = downHold;
                // } else {
                    if (spriteNum == 1) image = downIdle;
                    if (spriteNum == 2) image = down1;
                    if (spriteNum == 3) image = down2;
                // }
                break;
            case "left":
                // if (isHolding) {
                //     image = leftHold;
                // } else {
                    if (spriteNum == 1) image = leftIdle;
                    if (spriteNum == 2) image = left1;
                    if (spriteNum == 3) image = left2;
                // }
                break;
            case "right":
                // if (isHolding) {
                //     image = rightHold;
                // } else {
                    if (spriteNum == 1) image = rightIdle;
                    if (spriteNum == 2) image = right1;
                    if (spriteNum == 3) image = right2;
                // }
                break;
            }
        }

        // VISUAL INDICATOR ACTIVE CHEF
        if (isActive) {
            // Gambar panah kecil di atas kepala chef yang aktif
            g2.setColor(Color.YELLOW);
            int arrowX = x + gp.tileSize/2 - 5;
            int arrowY = y - 10;
            int[] xPoints = {arrowX, arrowX + 10, arrowX + 5};
            int[] yPoints = {arrowY, arrowY, arrowY + 5};
            g2.fillPolygon(xPoints, yPoints, 3);
        }

        // Draw Chef
        g2.drawImage(image, x, y, gp.tileSize, gp.tileSize, null);

        // Draw Item yang dipegang (Ambil data dari Chef Logic)
        if (chef.heldItem != null) {
            // Update posisi item agar mengikuti chef (di atas kepala)
            chef.heldItem.screenX = x;
            
            // PANGGIL METHOD DRAW ITEM (Agar logika stacking plate jalan)
            // Item digambar sedikit lebih tinggi agar terlihat dipegang tangan yang diangkat
            chef.heldItem.screenY = y - gp.tileSize/2 - 5; 
            chef.heldItem.draw(g2, gp);
        }

        // --- DEBUG: GAMBAR HITBOX ---
        g2.setColor(Color.RED); // Set warna merah
        g2.drawRect(x + solidArea.x, y + solidArea.y, solidArea.width, solidArea.height);
    }
}
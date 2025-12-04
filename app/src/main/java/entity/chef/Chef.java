package entity.chef;

// import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import entity.Entity;
import main.GamePanel;
import main.InputHandler;
import object.GameObject;
import object.items.Item;

public class Chef extends Entity{
    
    GamePanel gp;
    InputHandler inputH;

    int standCounter = 0;
    Item currentItem;

    public Chef(GamePanel gp, InputHandler inputH){

        super(gp);
        this.gp = gp;
        this.inputH = inputH;

        // ini masih tentatif berubah dan mungkin bisa jadi memang berubah karena 
        // ini tuh tergantung banget kita set nya berapa
        // Dan juga ini tuh untuk nge set bounding box si chefnya aja sih
        solidArea = new Rectangle();
        solidArea.x = 8;
        solidArea.y = 16;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 32;
        solidArea.height = 32;
        
        // ini untuk nge set lokasi si chef nya bakal spawn di mana, tentunya nanti 
        // bakal ada 2 chef gitu ya jadi perlu di pikirin lagi ini
        setDefaultValues();

        // ini untuk nge set semua image animasi nya, jadi 
        // tiap sprite itu di set menggunakan method ini
        getChefImage();
    }

    public void setDefaultValues() {
        
        super.x = gp.tileSize * 8; // untuk chef2 itu gp.tileSize * 8 // 6
        super.y = gp.tileSize * 5; // untuk chef2 itu gp.tileSize * 5 // 2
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
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // method ini untuk update perilaku si chef sih, jadi semua logic si chef bakal 
    // ngapain ketika berinteraksi dengan tile ini atau object ini ada di method ini
    public void update() {
        
        if (inputH.upPressed || inputH.downPressed || inputH.leftPressed || inputH.rightPressed) {
            if (inputH.upPressed == true) {
                super.direction = "up";
            }
            else if (inputH.downPressed == true) {
                super.direction = "down";
            }
            else if (inputH.leftPressed == true) {
                super.direction = "left";
            }
            else if (inputH.rightPressed == true) {
                super.direction = "right";
            }
            
            // CHECK TILE COLLISION
            collisionOn = false;
            gp.cChecker.checkTile(this);

            // IF COLLISION IS FALSE, CHEF CAN MOVE 
            if (collisionOn == false) {

                switch (direction) {
                    case "up": super.y -= super.speed; break;
                    case "down": super.y += super.speed; break;
                    case "left": super.x -= super.speed; break;
                    case "right": super.x += super.speed; break;
                }
            }

            // Animate walking
            super.spriteCounter++;
            if (super.spriteCounter > 15) {
                if (super.spriteNum == 2) {
                    super.spriteNum = 3;
                }
                else {
                    super.spriteNum = 2;
                }
                super.spriteCounter = 0;
            }
        }
        else { // If no button is pressed then reset to idle frame
            
            this.standCounter++;

            if (standCounter == 35) {
                super.spriteNum = 1;
                this.standCounter = 0;
            }

        }
        if (inputH.actionPressed) {
            int objIndex = gp.cChecker.checkObject(this, true);
            pickUpObject(objIndex);
            inputH.actionPressed = false;

            // OPTIONAL:
            // inputH.actionPressed = false; // kalau mau one-tap (tidak repeat setiap frame)
        }
        
    }

    // ambil info inventori chef (apa yang dipegang chef)
    public Item getCurrentItem(){
        return currentItem;
    }

    // set biar chef pegang sesuatu
    public void setCurrentItem(Item item){
        this.currentItem = item;
    }

    // ini method khusus untuk pickUpObject tapi logic kode nya bisa di
    // pakai untuk action chef lainnya, seperti drop Item, throw item
    public void pickUpObject(int i) {
        // jika index 999, maka chef tidak menyentuh object apapun.
        // jika index bukan 999, maka chef menyentuh object dan
        // index menyatakan object apa yang disentuh (index adalah key 
        // untuk akses jenis object apa yang di sentuh di array obj[] pada GamePanel class)
        if (i != 999) {
            GameObject object = gp.obj[i];

            if (object instanceof object.stations.Station) {
            object.stations.Station station = (object.stations.Station) object;
            station.interact(this);
            return;
            }
            // String objectName = gp.obj[i].name;
            // switch (objectName) {
            //     case "Cooking Station":
            //         // harusnya ini manggil method interaksi dengan CookingStatin
            //         // cth: CookingStation.interact(this) jadi nanti di CookingStation nya, 
            //         // method interact nya bakal gini harusnya (bebas sih dia mau void, atau 
            //         // return sesuatu, atur2 aja, ini cuman contoh): void interact (Chef chef)
            //         // ato ga void interact (Chef chef) 
            //         // nanti penamaan Class Chef diubah menjadi Chef sih kayaknya

            //         // oh ya btw, hrusnya CookingStation tuh extends abstract class 
            //         // Stations/abstract class GameObject/implements interface Stations, 
            //         // Sesuai kesepakatan kelompok aja
            //         break;
            
            //     default:
            //         break;
        }
    }
    

    // method ini basically untuk menentukan di tiap frame, 
    // image apa dari sprite apa yang bakal di draw ke screen. 
    public void draw(Graphics2D g2){

        // g2.setColor(Color.white);

        // g2.fillRect(super.x, super.y, gp.tileSize, gp.tileSize);
        
        BufferedImage image = null;

        switch (super.direction) {
            case "up":
                if (super.spriteNum == 1) {
                    image = super.upIdle;
                }
                if (super.spriteNum == 2) {
                    image = super.up1;
                }
                if (super.spriteNum == 3) {
                    image = super.up2;
                }
                break;
            case "down":
                if (super.spriteNum == 1) {
                    image = super.downIdle;
                }
                if (super.spriteNum == 2) {
                    image = super.down1;
                }
                if (super.spriteNum == 3) {
                    image = super.down2;
                }    
                break;
            case "left":
                if (super.spriteNum == 1) {
                    image = super.leftIdle;
                }
                if (super.spriteNum == 2) {
                    image = super.left1;
                }
                if (super.spriteNum == 3) {
                    image = super.left2;
                }
                break;
            case "right":
                if (super.spriteNum == 1) {
                    image = super.rightIdle;
                }
                if (super.spriteNum == 2) {
                    image = super.right1;
                }
                if (super.spriteNum == 3) {
                    image = super.right2;
                }
                break;
        }

        g2.drawImage(image, super.x, super.y, gp.tileSize, gp.tileSize, null);

    }

}

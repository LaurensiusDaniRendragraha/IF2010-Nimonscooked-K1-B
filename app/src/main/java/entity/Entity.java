package entity;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import main.GamePanel;

public abstract class Entity {

    // untuk koordinat chef dan kecepatan si chef bergerak
    // atau juga bisa yang dipakai hanya x dan y, ini sebenernya untuk entity aja sih, 
    // kalau real obect malahan di handle sama class lainnya
    // karena di project ini entity nya hanya ada chef, maka yaudah Entity Class *slash* entity class 
    // ini sebenernya hanya untuk chef, yaitu si chef saja
    public GamePanel gp;
    public int x, y;
    public int speed;

    // untuk animasi chefnya
    public BufferedImage upIdle, up1, up2, downIdle, down1, down2, leftIdle, left1, left2, rightIdle, right1, right2;
    
    // VARIABLE IMAGE HOLDING
    public BufferedImage upHold, downHold, leftHold, rightHold;
    
    public String direction;

    // untuk animasi Dash chefnya
    public BufferedImage upDash, downDash, leftDash, rightDash;

    // attribut ini basically cuman untuk nge bantu animasinya aja sih
    public int spriteCounter = 0;
    public int spriteNum = 1;
    public int spriteDirection = 1;

    // attribut ini untuk nge set si bounding box atau boundary dari si chefnya, 
    // jadi bounding box chefnya dimana jika intersect bounding box chef ini 
    // dengan bounding box object lainnya akan bisa dilakukan interaksi. 
    // Tentunya cara interaksinya dan syarat direction dari object yang ingin di interaksi
    // di handle oleh class si object itu sendiri.
    public Rectangle solidArea;
    public int solidAreaDefaultX, solidAreaDefaultY;
    public boolean collisionOn = false;

    public Entity(GamePanel gp) {
        this.gp = gp;
    }
}

// class ini untuk nge cek aja apakah terjadi collision atau tidak, 
// terjadi collisionnya juga dari direction object yang mana? apakah 
// ketika entity berinteraksi dengan cara up ke object, down ke object
// atau right ke object atau left ke object

package main;

import entity.Entity;

public class CollisionChecker {

    GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    public void checkTile(Entity entity) {
        
        int entityLeftX = entity.x + entity.solidArea.x;
        int entityRightX = entity.x + entity.solidArea.x + entity.solidArea.width;
        int entityTopY = entity.y + entity.solidArea.y;
        int entityBottomY = entity.y + entity.solidArea.y + entity.solidArea.height;

        int entityLeftCol = entityLeftX/gp.tileSize;
        int entityRightCol = entityRightX/gp.tileSize;
        int entityTopRow = entityTopY/gp.tileSize;
        int entityBottomRow = entityBottomY/gp.tileSize;

        int tileNum1, tileNum2;

        switch (entity.direction) {
            case "up":
                entityTopRow = (entityTopY - entity.speed)/gp.tileSize;
                tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];
                tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];
                if (gp.tileM.tiles[tileNum1].collision == true || gp.tileM.tiles[tileNum2].collision == true) {
                    entity.collisionOn = true;
                }
                break;
            case "down":
                entityBottomRow = (entityBottomY + entity.speed)/gp.tileSize;
                tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow];
                tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];
                if (gp.tileM.tiles[tileNum1].collision == true || gp.tileM.tiles[tileNum2].collision == true) {
                    entity.collisionOn = true;
                }
                break;
            case "left":
                entityLeftCol = (entityLeftX - entity.speed)/gp.tileSize;
                tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];
                tileNum2 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow];
                if (gp.tileM.tiles[tileNum1].collision == true || gp.tileM.tiles[tileNum2].collision == true) {
                    entity.collisionOn = true;
                }
                break;
            case "right":
                entityRightCol = (entityRightX + entity.speed)/gp.tileSize;
                tileNum1 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];
                tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];
                if (gp.tileM.tiles[tileNum1].collision == true || gp.tileM.tiles[tileNum2].collision == true) {
                    entity.collisionOn = true;
                }
                break;
        }
    }

    public int checkObject(Entity entity, boolean chef) {

        int index = 999;

        // Loop ke array STATIONS
        for (int i = 0; i < gp.stations.length; i++) {
            if (gp.stations[i] != null) {

                // Get entity's solid area position
                entity.solidArea.x = entity.x + entity.solidArea.x; 
                entity.solidArea.y = entity.y + entity.solidArea.y; 

                // Get the STATION'S solid area position
                gp.stations[i].solidArea.x = gp.stations[i].screenX + gp.stations[i].solidArea.x;
                gp.stations[i].solidArea.y = gp.stations[i].screenY + gp.stations[i].solidArea.y;

                switch (entity.direction) {
                    case "up":
                        entity.solidArea.y -= entity.speed;
                        if (entity.solidArea.intersects(gp.stations[i].solidArea)) { 
                            // System.out.println("up collision!");
                            if (gp.stations[i].collision == true) {
                                entity.collisionOn = true;
                            }
                            if (chef == true) { 
                                index = i;
                            }
                        }
                        break;
                    case "down":
                        entity.solidArea.y += entity.speed;
                        if (entity.solidArea.intersects(gp.stations[i].solidArea)) { 
                            // System.out.println("down collision!");
                            if (gp.stations[i].collision == true) {
                                entity.collisionOn = true;
                            }
                            if (chef == true) {
                                index = i;
                            }
                        }
                        break;
                    case "left":
                        entity.solidArea.x -= entity.speed;
                        if (entity.solidArea.intersects(gp.stations[i].solidArea)) { 
                            // System.out.println("left collision!");
                            if (gp.stations[i].collision == true) {
                                entity.collisionOn = true;
                            }
                            if (chef == true) {
                                index = i;
                            }
                        }
                        break;
                    case "right":
                        entity.solidArea.x += entity.speed;
                        if (entity.solidArea.intersects(gp.stations[i].solidArea)) { 
                            // System.out.println("right collision!");
                            if (gp.stations[i].collision == true) {
                                entity.collisionOn = true;
                            }
                            if (chef == true) {
                                index = i;
                            }
                        }
                        break;
                }

                // Reset solidArea defaults
                entity.solidArea.x = entity.solidAreaDefaultX;
                entity.solidArea.y = entity.solidAreaDefaultY;
                gp.stations[i].solidArea.x = gp.stations[i].solidAreaDefaultX;
                gp.stations[i].solidArea.y = gp.stations[i].solidAreaDefaultY;
            }
        }

        // jadi kalau ni method return index = 999, maka ia tidak menyentuh object apapun
        // tapi kalau bukan 999, berarti index yang di return adalah index ke object yang di sentuh di array obj[] di GamePanel
        return index;
    }

    // Cek tabrakan dengan Entity lain (Chef vs Chef)
    public int checkEntity(Entity entity, Entity[] targets) {
        int index = 999;

        for (int i = 0; i < targets.length; i++) {
            if (targets[i] != null && targets[i] != entity) { // Jangan cek diri sendiri

                // Get entity solid area position
                entity.solidArea.x = entity.x + entity.solidArea.x;
                entity.solidArea.y = entity.y + entity.solidArea.y;

                // Get target solid area position
                targets[i].solidArea.x = targets[i].x + targets[i].solidArea.x;
                targets[i].solidArea.y = targets[i].y + targets[i].solidArea.y;

                switch (entity.direction) {
                    case "up": entity.solidArea.y -= entity.speed; break;
                    case "down": entity.solidArea.y += entity.speed; break;
                    case "left": entity.solidArea.x -= entity.speed; break;
                    case "right": entity.solidArea.x += entity.speed; break;
                }

                if (entity.solidArea.intersects(targets[i].solidArea)) {
                    entity.collisionOn = true;
                    index = i;
                }

                // Reset
                entity.solidArea.x = entity.solidAreaDefaultX;
                entity.solidArea.y = entity.solidAreaDefaultY;
                targets[i].solidArea.x = targets[i].solidAreaDefaultX;
                targets[i].solidArea.y = targets[i].solidAreaDefaultY;
            }
        }
        return index;
    }
}


/*
for (int i = 0; i < gp.obj.length; i++) {
            if (gp.stations[i] != null) {

                // Get entity's solid area position
                entity.solidArea.x = entity.x + entity.solidArea.x; // This entity.solidArea.x is the boundary box for the rectangle's x
                entity.solidArea.y = entity.y + entity.solidArea.y; // same as top

                // Get the object's solid area position
                gp.obj[i].solidArea.x = gp.obj[i].screenX + gp.obj[i].solidArea.x;
                gp.obj[i].solidArea.y = gp.obj[i].screenY + gp.obj[i].solidArea.y;

                switch (entity.direction) {
                    case "up":
                        entity.solidArea.y -= entity.speed;
                        if (entity.solidArea.intersects(gp.obj[i].solidArea)) { // basically that intersects method from the rectangle object is checking wether or not the two object is intersecting with each other or not // or just is it colliding or not i guess
                            System.out.println("up collision!");
                            if (gp.obj[i].collision == true) {
                                entity.collisionOn = true;
                            }
                            if (chef == true) { // ini chef == true sebenernya cuman dipakai kalau si chef1 itu mau collision dengan chef2 (basically interacts dengan chef lainnya, tapi dalam kasus kita, 2 chef itu tidak berinteraksi satu sama lain sama sekali, jadi mungkin ini agak unnecesarry kayaknya)
                                index = i;
                            }
                        }
                        break;
                    case "down":
                        entity.solidArea.y += entity.speed;
                        if (entity.solidArea.intersects(gp.obj[i].solidArea)) { // basically that intersects method from the rectangle object is checking wether or not the two object is intersecting with each other or not // or just is it colliding or not i guess
                            System.out.println("down collision!");
                            if (gp.obj[i].collision == true) {
                                entity.collisionOn = true;
                            }
                            if (chef == true) {
                                index = i;
                            }
                        }
                        break;
                    case "left":
                        entity.solidArea.x -= entity.speed;
                        if (entity.solidArea.intersects(gp.obj[i].solidArea)) { // basically that intersects method from the rectangle object is checking wether or not the two object is intersecting with each other or not // or just is it colliding or not i guess
                            System.out.println("left collision!");
                            if (gp.obj[i].collision == true) {
                                entity.collisionOn = true;
                            }
                            if (chef == true) {
                                index = i;
                            }
                        }
                        break;
                    case "right":
                        entity.solidArea.x += entity.speed;
                        if (entity.solidArea.intersects(gp.obj[i].solidArea)) { // basically that intersects method from the rectangle object is checking wether or not the two object is intersecting with each other or not // or just is it colliding or not i guess
                            System.out.println("right collision!");
                            if (gp.obj[i].collision == true) {
                                entity.collisionOn = true;
                            }
                            if (chef == true) {
                                index = i;
                            }
                        }
                        break;
                }

                // set it to default again to stop it from infinitely incrementing
                entity.solidArea.x = entity.solidAreaDefaultX;
                entity.solidArea.y = entity.solidAreaDefaultY;
                gp.obj[i].solidArea.x = gp.obj[i].solidAreaDefaultX;
                gp.obj[i].solidArea.y = gp.obj[i].solidAreaDefaultY;
            }
        }
*/
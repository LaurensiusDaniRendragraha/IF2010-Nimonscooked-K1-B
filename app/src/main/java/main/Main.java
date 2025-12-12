package main;

import javax.swing.JFrame;

public class Main {
    
    public static GamePanel gp; // Static agar bisa diakses OBJ_ServingCounter

    public static void main(String[] args){
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("Nimonscooked");

        gp = new GamePanel(); // Inisialisasi gp
        window.add(gp);       // Masukkan gp ke window

        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);

        gp.setupGame();       // Panggil setupGame dari gp
        gp.startGameThread(); // Panggil thread dari gp
    }
}
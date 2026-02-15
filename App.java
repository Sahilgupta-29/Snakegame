import java.awt.Color;
import java.awt.Font;
import javax.swing.*;

public class App {
    public static void main(String[] args) throws Exception {

        // Set system look and feel
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

        int boardheight = 600;
        int boardwidth = 600;

        JFrame frame = new JFrame("Snake Game - Enhanced Edition");
        frame.setSize(boardwidth, boardheight);
        frame.setResizable(false);
        frame.setBackground(Color.BLACK);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Snakegame Sgame = new Snakegame(boardwidth, boardheight);
        frame.add(Sgame);

        frame.pack();
        frame.setVisible(true);
        Sgame.requestFocus();
    }
}
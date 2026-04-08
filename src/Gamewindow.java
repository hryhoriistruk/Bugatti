package bugatti;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameWindow extends JFrame {

    private GamePanel gamePanel;

    public GameWindow() {
        setTitle("Bugatti Bolide — Cockpit Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        gamePanel = new GamePanel();
        add(gamePanel);

        pack();
        setLocationRelativeTo(null);

        // Forward key events to game panel
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e)  { gamePanel.keyPressed(e.getKeyCode()); }
            @Override public void keyReleased(KeyEvent e) { gamePanel.keyReleased(e.getKeyCode()); }
        });

        setFocusable(true);
    }
}

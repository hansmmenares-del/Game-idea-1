package com.hans;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import com.hans.render.GamePanel;

public class App
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(
        () -> {
                try {
                    JFrame window = new JFrame("NogunNofun");
                    window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    window.setResizable(false);
                    window.setContentPane(new GamePanel());
                    window.pack();
                    window.setLocationRelativeTo(null);
                    window.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        );
    }
}

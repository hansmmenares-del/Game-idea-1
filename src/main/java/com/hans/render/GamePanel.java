package com.hans.render;

import java.net.URL;
import java.util.Map;
import java.awt.Color;
import java.util.HashMap;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.IOException;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;
import javax.swing.ImageIcon;
import javax.imageio.ImageIO;

import com.hans.entity.character.nofunners.NoFunner;
import com.hans.entity.character.nogunners.NoGunners;

/**
 * GamePanel
 */
public class GamePanel extends JPanel
{
    private NoFunner player1;
    private NoGunners player2;
    private static final int FLOOR_Y = 436;
    public GamePanel() throws IOException
    {
        setPreferredSize(new java.awt.Dimension(960, 540));
        setBackground(Color.WHITE);

        BufferedImage sprite1 = createIdleSprite("character_1");
        BufferedImage sprite2 = createIdleSprite("character_2");

        player1 = new NoFunner(
            260, 360, 96, 80,
            true, true,
            createSpriteMap(sprite1),
            100, 100, 100,
            0, 0, 0, 0, 0
        );

        player2 = new NoGunners(
            604, 360, 96, 80,
            true, true,
            createSpriteMap(sprite2),
            100, 100, 100,
            0, 0, 0, 0, 0
        );

        player2.setFacingRight(false);
    }

    private BufferedImage createIdleSprite(String character) throws IOException
    {
        String path = "/com/hans/entity/sprites/" + character + "/body/";

        BufferedImage canvas = new BufferedImage(
            96, 80, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = canvas.createGraphics();

        g.drawImage(loadImage(path + "left_foot.png"), 17, 66, null);
        g.drawImage(loadImage(path + "right_foot.png"), 41, 66, null);

        g.drawImage(loadImage(path + "torso.png"), 23, 40, null);

        g.drawImage(loadImage(path + "left_hand.png"), 26, 40, null);
        g.drawImage(loadImage(path + "right_hand.png"), 50, 40, null);

        g.drawImage(loadImage(path + "rage_head.png"), 22, 11, null);

        g.dispose();

        return canvas;
    }

    private BufferedImage loadImage(String path) throws IOException
    {
        URL resource = getClass().getResource(path);

        if (resource == null)
        {
            throw new IOException("Sprite not found: " + path);
        }

        return ImageIO.read(resource);
    }

    private Map<String, ImageIcon[]> createSpriteMap(BufferedImage sprite)
    {
        Map<String, ImageIcon[]> sprites = new HashMap<String, ImageIcon[]>();

        sprites.put("Idle", new ImageIcon[] {
            new ImageIcon(sprite)
        });

        return sprites;
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        // Draw floor
        g2.setColor(Color.BLACK);
        g2.drawLine(0, FLOOR_Y, getWidth(), FLOOR_Y);

        // Draw fighters
        player1.render(g2);
        player2.render(g2);

        g2.dispose();
    }
}
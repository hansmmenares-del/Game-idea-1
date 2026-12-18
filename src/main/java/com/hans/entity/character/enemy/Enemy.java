package com.hans.entity.character.enemy;

import java.awt.Graphics2D;
import java.util.Map;

import javax.swing.ImageIcon;

import com.hans.entity.Entity;
import com.hans.interfaces.CharacterAppearance;

public class Enemy extends Entity implements CharacterAppearance
{
    public Enemy(
        double x,
        double y,
        int width,
        int height,
        boolean isActive,
        boolean isVisible,
        Map<String, ImageIcon[]> sprites)
    {
        super(x, y, width, height, isActive, isVisible, sprites);
        setSprites("Enemy Face", "src/main/resources/com/hans/entity/fighter/face.png");
    }
    
    @Override public void update(){}
    @Override public void render(Graphics2D g){}

}

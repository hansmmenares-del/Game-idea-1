package com.hans.entity.character.nofunners;

import java.util.Map;

import javax.swing.ImageIcon;

import com.hans.entity.character.Fighter;

public class NoFunner extends Fighter
{
    public NoFunner(
        double x,
        double y,
        int width,
        int height,
        boolean isActive,
        boolean isVisible,
        Map<String, ImageIcon[]> sprites)
    {
        super(
            x,
            y,
            width,
            height,
            isActive,
            isVisible,
            sprites
        );
    }
}

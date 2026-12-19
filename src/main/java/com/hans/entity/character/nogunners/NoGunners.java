package com.hans.entity.character.nogunners;

import java.awt.Rectangle;
import java.util.Map;

import javax.swing.ImageIcon;

import com.hans.combat.Attack;
import com.hans.entity.character.Fighter;

public class NoGunners extends Fighter
{
    public NoGunners(
        double x,
        double y,
        int width,
        int height,
        boolean isActive,
        boolean isVisible,
        Map<String, ImageIcon[]> sprites,
        double health,
        double energy,
        double defense,
        double healthRecoverRate,
        double energyRecoverRate,
        double defenseRecoverRate,
        double rageLevelRecoverRate,
        double rageLevel)
    {
        super(
            x,
            y,
            width,
            height,
            isActive,
            isVisible,
            sprites,
            health,
            energy,
            defense,
            healthRecoverRate,
            energyRecoverRate,
            defenseRecoverRate,
            rageLevelRecoverRate,
            rageLevel
        );

        setAttack(0, new Attack("Quick Jab", 7.0, new Rectangle(6, 28, 52, 22), 170, 420));
        setAttack(1, new Attack("Strong Hook", 12.0, new Rectangle(8, 22, 60, 28), 260, 700));
        setAttack(2, new Attack("Low Kick", 16.0, new Rectangle(4, 42, 66, 28), 320, 950));
    }
}
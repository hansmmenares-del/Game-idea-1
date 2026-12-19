package com.hans.entity.character.nofunners;

import java.awt.Rectangle;
import java.util.Map;

import javax.swing.ImageIcon;

import com.hans.combat.Attack;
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

        setAttack(0, new Attack("Jab", 8.0, new Rectangle(6, 28, 54, 22), 160, 320));
        setAttack(1, new Attack("Heavy Hook", 14.0, new Rectangle(8, 22, 62, 28), 240, 550));
        setAttack(2, new Attack("Rage Kick", 20.0, new Rectangle(4, 40, 70, 30), 300, 800));
    }
}
package com.hans.entity.character.nogunners;

import java.util.Map;

import javax.swing.ImageIcon;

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
    }
}

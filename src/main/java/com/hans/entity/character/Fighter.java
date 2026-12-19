package com.hans.entity.character;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.util.Map;
import javax.swing.ImageIcon;
import com.hans.animation.AnimationManager;
import com.hans.combat.Attack;
import com.hans.entity.Entity;

/**
 * Represents an abstract combat character that extends {@link Entity}.
 * It manages combat attributes such as health, energy, defense and rage,
 * as well as its current state.
 * @author Bahgarska
 */
public abstract class Fighter extends Entity
{
    /** Maximum health points a Fighter can have. **/
    private static final double MAX_HEALTH = 100;
    /** Maximum energy points a Fighter can have. **/
    private static final double MAX_ENERGY = 100;
    /** Maximum defense points a Fighter can have. **/
    private static final double MAX_DEFENSE = 100;
    /** Maximum rage level a Fighter can reach. **/
    private static final double MAX_RAGELEVEL = 100;
    /** Current health points of the Fighter. **/
    private double health;
    /** Current energy points available to the Fighter. **/
    private double energy;
    /** Current defense points of the Fighter. **/
    private double defense;
    /** Amount of health recovered over a recovery interval. **/
    private double healthRecoverRate;
    /** Amount of energy recovered over a recovery interval. **/
    private double energyRecoverRate;
    /** Amount of defense recovered over a recovery interval. **/
    private double defenseRecoverRate;
    /** Amount of rage level recovered over a recovery interval. **/
    private double rageLevelRecoverRate;
    /** Current rage level accumulated by the Fighter. **/
    private double rageLevel;
    /** Indicates whether the Fighter is currently in rage mode. **/
    private boolean inRage;
    /** Indicates whether the Fighter is alive. **/
    private boolean alive;
    /** Indicates whether the Fighter is currently tired. **/
    private boolean tired;

    private boolean facingRight = true;
    private AnimationManager animationManager;
    private Attack[] attacks;
    private int activeAttackIndex;
    private double velocityY;
    private boolean onGround;
    private long hitFlashEndTimeMs;

    public void setFacingRight(boolean facingRight)
    {
        this.facingRight = facingRight;
    }

    public boolean isFacingRight()
    {
        return this.facingRight;
    }

    public Fighter(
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
        double rageLevel
    )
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
        this.alive = true;
        this.inRage = false;
        this.animationManager = new AnimationManager();
        this.attacks = new Attack[3];
        this.activeAttackIndex = -1;
        this.velocityY = 0;
        this.onGround = true;
        this.hitFlashEndTimeMs = 0;
        setHealthRecoverRate(healthRecoverRate);
        setEnergyRecoverRate(energyRecoverRate);
        setDefenseRecoverRate(defenseRecoverRate);
        setRageLevelRecoverRate(rageLevelRecoverRate);
        setEnergy(energy);
        setDefense(defense);
        setRageLevel(rageLevel);
        setHealth(health);
    }

    public void setAlive(boolean alive)
    {
        if (!alive)
        {
            this.alive = false;
            this.health = 0;
            this.energy = 0;
            this.defense = 0;
            this.rageLevel = 0;
            this.inRage = false;
            this.tired = true;
            setHealth(0);
        }
    }

    public void setTired(boolean tired)
    {
        this.tired = tired;
    }

    public void revive()
    {
        if (this.alive)
        {
            return;
        }

        this.alive = true;

        this.health = MAX_HEALTH;
        this.energy = MAX_ENERGY;
        this.defense = MAX_DEFENSE;
        this.rageLevel = 0;

        this.inRage = false;
        this.tired = false;
    }

    public void setHealth(double health)
    {
        if (!this.alive)
        {
            return;
        }
        if (health < 0)
        {
            health = 0;
        }
        if (health > MAX_HEALTH)
        {
            health = MAX_HEALTH;
        }
        this.health = health;
        if (this.health == 0)
        {
            setAlive(false);
        }
    }

    public void setEnergy(double energy)
    {
        if (!this.alive)
        {
            return;
        }
        if (energy < 0)
        {
            energy = 0;
        }
        if (energy > MAX_ENERGY)
        {
            energy = MAX_ENERGY;
        }
        this.energy = energy;
        if (this.energy <= 10)
        {
            setTired(true);
        }
        else
        {
            setTired(false);
        }
    }

    public void setDefense(double defense)
    {
        if (!this.alive)
        {
            return;
        }
        if (defense < 0)
        {
            defense = 0;
        }
        if (defense > MAX_DEFENSE)
        {
            defense = MAX_DEFENSE;
        }
        this.defense = defense;
    }

    public void setHealthRecoverRate(double healthRecoverRate)
    {
        if (healthRecoverRate < 0)
        {
            healthRecoverRate = 0;
        }
        this.healthRecoverRate = healthRecoverRate;
    }

    public void setEnergyRecoverRate(double energyRecoverRate)
    {
        if (energyRecoverRate < 0)
        {
            energyRecoverRate = 0;
        }
        this.energyRecoverRate = energyRecoverRate;
    }

    public void setDefenseRecoverRate(double defenseRecoverRate)
    {
        if (defenseRecoverRate < 0)
        {
            defenseRecoverRate = 0;
        }
        this.defenseRecoverRate = defenseRecoverRate;
    }

    public void setRageLevelRecoverRate(double rageLevelRecoverRate)
    {
        if (rageLevelRecoverRate < 0)
        {
            rageLevelRecoverRate = 0;
        }
        this.rageLevelRecoverRate = rageLevelRecoverRate;
    }

    public void setRageLevel(double rageLevel)
    {
        if (!this.alive)
        {
            return;
        }
        if (rageLevel < 0)
        {
            rageLevel = 0;
        }
        if (rageLevel > MAX_RAGELEVEL)
        {
            rageLevel = MAX_RAGELEVEL;
        }
        this.rageLevel = rageLevel;
    }

    public void setInRage(boolean inRage)
    {
        if (!this.alive)
        {
            return;
        }
        this.inRage = inRage;
    }

    public double getHealth()
    {
        return this.health;
    }

    public double getEnergy()
    {
        return this.energy;
    }

    public double getDefense()
    {
        return this.defense;
    }

    public double getHealthRecoverRate()
    {
        return this.healthRecoverRate;
    }

    public double getEnergyRecoverRate()
    {
        return this.energyRecoverRate;
    }

    public double getDefenseRecoverRate()
    {
        return this.defenseRecoverRate;
    }

    public double getRageLevelRecoverRate()
    {
        return this.rageLevelRecoverRate;
    }

    public double getRageLevel()
    {
        return this.rageLevel;
    }

    public boolean isInRage()
    {
        return this.inRage;
    }

    public boolean isAlive()
    {
        return this.alive;
    }

    public boolean isTired()
    {
        return this.tired;
    }

    public void setAttack(int index, Attack attack)
    {
        if (index < 0 || index >= attacks.length)
        {
            return;
        }
        attacks[index] = attack;
    }

    public Attack getAttack(int index)
    {
        if (index < 0 || index >= attacks.length)
        {
            return null;
        }
        return attacks[index];
    }

    public Attack[] getAttacks()
    {
        return this.attacks;
    }

    public Attack getActiveAttack()
    {
        if (activeAttackIndex < 0 || activeAttackIndex >= attacks.length)
        {
            return null;
        }
        return attacks[activeAttackIndex];
    }

    public int getActiveAttackIndex()
    {
        return this.activeAttackIndex;
    }

    public boolean isAttacking()
    {
        Attack activeAttack = getActiveAttack();
        if (activeAttack == null)
        {
            return false;
        }
        return activeAttack.isActive();
    }

    public boolean startAttack(int index)
    {
        if (!alive)
        {
            return false;
        }
        if (isAttacking())
        {
            return false;
        }
        Attack attack = getAttack(index);
        if (attack == null || !attack.canExecute())
        {
            return false;
        }
        attack.attackExecution();
        attack.positionHitbox(getX(), getY(), getWidth(), getHeight(), facingRight);
        activeAttackIndex = index;
        if (animationManager != null)
        {
            String animName = "Attack" + (index + 1);
            animationManager.forcePlay(animName);
        }
        return true;
    }

    public void takeDamage(double amount)
    {
        if (!alive || amount <= 0)
        {
            return;
        }
        setHealth(getHealth() - amount);
        triggerHitFlash(140);
    }

    public void triggerHitFlash(long durationMs)
    {
        if (durationMs < 0)
        {
            durationMs = 0;
        }
        hitFlashEndTimeMs = System.currentTimeMillis() + durationMs;
    }

    public boolean isHitFlashing()
    {
        return System.currentTimeMillis() < hitFlashEndTimeMs;
    }

    public double getVelocityY()
    {
        return this.velocityY;
    }

    public void setVelocityY(double velocityY)
    {
        this.velocityY = velocityY;
    }

    public boolean isOnGround()
    {
        return this.onGround;
    }

    public void setOnGround(boolean onGround)
    {
        this.onGround = onGround;
    }

    public AnimationManager getAnimationManager()
    {
        return this.animationManager;
    }

    public void setAnimationManager(AnimationManager animationManager)
    {
        this.animationManager = animationManager;
    }

    public void playAnimation(String name)
    {
        if (animationManager != null)
        {
            animationManager.play(name);
        }
    }

    public void resetCombatState()
    {
        for (int i = 0; i < attacks.length; i++)
        {
            if (attacks[i] != null)
            {
                attacks[i].reset();
            }
        }
        activeAttackIndex = -1;
        velocityY = 0;
        onGround = true;
        hitFlashEndTimeMs = 0;
        if (animationManager != null)
        {
            animationManager.forcePlay("Idle");
        }
    }

    @Override
    public void update()
    {
        if (!alive)
        {
            for (int i = 0; i < attacks.length; i++)
            {
                if (attacks[i] != null && attacks[i].isActive())
                {
                    attacks[i].attackCancel();
                }
            }
            activeAttackIndex = -1;
            if (animationManager != null)
            {
                animationManager.play("Death");
                animationManager.update();
            }
            return;
        }

        for (int i = 0; i < attacks.length; i++)
        {
            Attack attack = attacks[i];
            if (attack != null)
            {
                attack.update();
                if (attack.isActive())
                {
                    attack.positionHitbox(getX(), getY(), getWidth(), getHeight(), facingRight);
                }
            }
        }

        if (activeAttackIndex != -1)
        {
            Attack activeAttack = getActiveAttack();
            if (activeAttack == null || !activeAttack.isActive())
            {
                activeAttackIndex = -1;
            }
        }

        if (animationManager != null)
        {
            animationManager.update();
        }
    }

    @Override
    public void render(Graphics2D g)
    {
        if (!isVisible())
        {
            return;
        }
        ImageIcon sprite = null;
        if (animationManager != null)
        {
            sprite = animationManager.getCurrentFrame();
        }
        if (sprite == null)
        {
            sprite = getSprite("Idle", 0);
        }
        if (sprite == null)
        {
            return;
        }
        Image image = sprite.getImage();
        int imgWidth = image.getWidth(null);
        int imgHeight = image.getHeight(null);
        if (imgWidth <= 0 || imgHeight <= 0)
        {
            return;
        }

        int x = (int) getX();
        int y = (int) getY();
        int width = getWidth();
        int height = getHeight();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        boolean hasDeathAnimation = false;
        if (animationManager != null)
        {
            hasDeathAnimation = animationManager.hasAnimation("Death");
        }
        if (!alive && !hasDeathAnimation)
        {
            AffineTransform transform = g2.getTransform();
            double pivotX = x + (width / 2.0);
            double pivotY = y + 52.0;
            if (facingRight)
            {
                g2.rotate(-Math.PI / 2.0, pivotX, pivotY);
            }
            else
            {
                g2.rotate(Math.PI / 2.0, pivotX, pivotY);
            }
            drawSprite(g2, image, x, y, width, height, imgWidth, imgHeight);
            g2.setTransform(transform);
        }
        else
        {
            drawSprite(g2, image, x, y, width, height, imgWidth, imgHeight);
        }

        if (isHitFlashing())
        {
            int bodyX = x + 17;
            if (!facingRight)
            {
                bodyX = x + width - 64;
            }
            g2.setColor(new Color(255, 50, 50, 95));
            g2.fillRect(bodyX, y + 11, 47, 65);
        }

        g2.dispose();
    }

    private void drawSprite(
        Graphics2D g2,
        Image image,
        int x,
        int y,
        int width,
        int height,
        int imgWidth,
        int imgHeight)
    {
        if (facingRight)
        {
            g2.drawImage(image, x, y, width, height, null);
        }
        else
        {
            g2.drawImage(
                image,
                x + width,
                y,
                x,
                y + height,
                0,
                0,
                imgWidth,
                imgHeight,
                null
            );
        }
    }
}
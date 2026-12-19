package com.hans.combat;

import java.awt.Rectangle;

/**
 * Represents an attack that can be executed by a fighter.
 * An attack contains damage, a hitbox, a duration and a cooldown.
 */
public class Attack
{
    private String name;
    private double damage;
    private Rectangle hitbox;
    private int offsetX;
    private int offsetY;
    private int rangeWidth;
    private int rangeHeight;
    private int duration;
    private long cooldown;
    private boolean active;
    private boolean hasHit;
    private long startTimeMs;
    private long cooldownEndTimeMs;

    /**
     * Creates an attack with the specified properties.
     *
     * @param name attack name.
     * @param damage damage inflicted on a successful hit.
     * @param hitbox rectangular collision area offsets and dimensions.
     * @param duration attack duration in milliseconds.
     * @param cooldown cooldown duration in milliseconds.
     */
    public Attack(String name, double damage, Rectangle hitbox, int duration, int cooldown)
    {
        this.name = name;
        this.damage = damage;
        if (hitbox != null)
        {
            this.offsetX = hitbox.x;
            this.offsetY = hitbox.y;
            this.rangeWidth = hitbox.width;
            this.rangeHeight = hitbox.height;
            this.hitbox = new Rectangle(hitbox);
        }
        else
        {
            this.offsetX = 0;
            this.offsetY = 0;
            this.rangeWidth = 0;
            this.rangeHeight = 0;
            this.hitbox = new Rectangle(0, 0, 0, 0);
        }
        this.duration = duration;
        this.cooldown = cooldown;
        this.active = false;
        this.hasHit = false;
        this.startTimeMs = 0;
        this.cooldownEndTimeMs = 0;
    }

    /**
     * Attempts to execute the attack.
     * The attack cannot start while active or on cooldown.
     */
    public void attackExecution()
    {
        if (active || isOnCooldown())
        {
            return;
        }
        active = true;
        hasHit = false;
        startTimeMs = System.currentTimeMillis();
        startCooldown(cooldown);
    }

    /**
     * Cancels the current attack.
     */
    public void attackCancel()
    {
        active = false;
    }

    /**
     * Starts the attack.
     */
    public void attackStart()
    {
        attackExecution();
    }

    /**
     * Ends the current attack.
     */
    public void attackEnd()
    {
        active = false;
    }

    /**
     * Resets the attack runtime timers and active state.
     */
    public void reset()
    {
        active = false;
        hasHit = false;
        startTimeMs = 0;
        cooldownEndTimeMs = 0;
    }

    /**
     * Updates the attack duration.
     * Deactivates the attack when its duration expires.
     */
    public void update()
    {
        if (!active)
        {
            return;
        }
        long currentTimeMs = System.currentTimeMillis();
        long elapsedTimeMs = currentTimeMs - startTimeMs;
        if (elapsedTimeMs >= duration)
        {
            attackEnd();
        }
    }

    /**
     * Positions the attack hitbox relative to the attacker and facing direction.
     */
    public void positionHitbox(
        double ownerX,
        double ownerY,
        int ownerWidth,
        int ownerHeight,
        boolean facingRight)
    {
        if (hitbox == null)
        {
            hitbox = new Rectangle(0, 0, rangeWidth, rangeHeight);
        }
        int centerX = (int) ownerX + (ownerWidth / 2);
        int hitboxX;
        if (facingRight)
        {
            hitboxX = centerX + offsetX;
        }
        else
        {
            hitboxX = centerX - offsetX - rangeWidth;
        }
        int hitboxY = (int) ownerY + offsetY;
        hitbox.setBounds(hitboxX, hitboxY, rangeWidth, rangeHeight);
    }

    /**
     * Checks whether the attack hitbox intersects the target bounds.
     *
     * @param targetBounds rectangular bounds of the target.
     * @return true if both rectangles intersect; false otherwise.
     */
    public boolean checkCollision(Rectangle targetBounds)
    {
        if (hitbox == null || targetBounds == null)
        {
            return false;
        }
        return hitbox.intersects(targetBounds);
    }

    /**
     * Checks whether the attack is currently on cooldown.
     *
     * @return true if the cooldown has not expired.
     */
    public boolean isOnCooldown()
    {
        return System.currentTimeMillis() < cooldownEndTimeMs;
    }

    public boolean canExecute()
    {
        return !active && !isOnCooldown();
    }

    public String getName()
    {
        return this.name;
    }

    public double getDamage()
    {
        return this.damage;
    }

    public Rectangle getHitbox()
    {
        return this.hitbox;
    }

    public int getDuration()
    {
        return this.duration;
    }

    public long getCooldown()
    {
        return this.cooldown;
    }

    public boolean isActive()
    {
        return this.active;
    }

    public boolean hasHit()
    {
        return this.hasHit;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public void setDamage(double damage)
    {
        this.damage = damage;
    }

    public void setHitbox(Rectangle hitbox)
    {
        if (hitbox != null)
        {
            this.offsetX = hitbox.x;
            this.offsetY = hitbox.y;
            this.rangeWidth = hitbox.width;
            this.rangeHeight = hitbox.height;
            this.hitbox = new Rectangle(hitbox);
        }
    }

    public void setActive(boolean active)
    {
        this.active = active;
    }

    public void setHasHit(boolean hasHit)
    {
        this.hasHit = hasHit;
    }

    /**
     * Starts the cooldown timer.
     *
     * @param cooldownTime cooldown duration in milliseconds.
     */
    public void startCooldown(long cooldownTime)
    {
        if (cooldownTime < 0)
        {
            cooldownTime = 0;
        }
        cooldownEndTimeMs = System.currentTimeMillis() + cooldownTime;
    }
}
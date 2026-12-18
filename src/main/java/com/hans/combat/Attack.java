package com.hans.combat;

import java.awt.Rectangle;

/**
 * Represents an attack that can be executed by a fighter.<p>
 * An attack contains information about its damage, hitbox, execution
 * duration, and cooldown. It also tracks whether it is currently active
 * and whether it has already hit a target.<p>
 * Attacks can be executed, cancelled, updated, and checked for
 * collisions against other entities.<p><b>
 * Example of use:</b>
 * <pre>
 * Rectangle hitbox = enemy.getBounds();
 * Attack lightPunch = new Attack(
 *     "Light Punch",
 *     10.0,
 *     hitbox,
 *     300,
 *     500
 * );
 * lightPunch.attackExecution();
 * if (lightPunch.isActive()) {
 *     System.out.println("Attack is executing!");
 * }</pre>
 * @see com.hans.entity.Entity#getBounds()
**/
public class Attack
{
    /** Identifies the attack by its name (e.g., Light Punch, Heavy Kick).**/
    private String name;
    /** Amount of damage inflicted when the attack successfully hits a target.**/
    private double damage;
    /** Rectangular collision area used to detect whether the attack hits a target.**/
    private Rectangle hitbox;
    /** Total duration of the attack, expressed in milliseconds.**/
    private int duration;
    /** Time the fighter must wait before executing this attack again, in milliseconds.**/
    private long cooldown;
    /** Indicates whether the attack is currently being executed.**/
    private boolean active;
    /** Indicates whether the attack has already hit a target during its execution.**/
    private boolean hasHit;

    /**
     * Creates an attack with the specified properties.<p>
     * The attack is initially inactive and has not hit any targets.
     * @param name the name identifying the attack.
     * @param damage the amount of damage inflicted on a successful hit.
     * @param hitbox the rectangular collision area of the attack.
     * @param duration the attack duration in milliseconds.
     * @param cooldown the cooldown duration in milliseconds.<p><b>
     * Example:</b>
     * <pre> Attack heavyKick = new Attack(
     *     "Heavy Kick",
     *     25.0,
     *     new Rectangle(20, 10, 60, 40),
     *     600,
     *     1000
     * );
     * </pre>
    **/
    public Attack(
        String name,
        double damage,
        Rectangle hitbox,
        int duration,
        int cooldown)
    {
        this.name = name;
        this.damage = damage;
        this.hitbox = hitbox;
        this.duration = duration;
        this.cooldown = cooldown;
        this.active = false;
        this.hasHit = false;
    }
    
    /**
     * Starts the execution of the attack.
     *
     * <p>Activates the attack and resets its hit registration,
     * allowing it to hit a target during the new execution.
     *
     * <p><b>Example:</b>
     * <pre>
     * attack.attackExecution();
     * </pre>
    **/
    public void attackExecution()
    {
        active = true; hasHit = false;
    }

    /**
     * Cancels the current attack execution.
     *
     * <p>Deactivates the attack, preventing it from being considered
     * active during subsequent collision checks performed by the game.
     *
     * <p><b>Example:</b>
     * <pre>
     * attack.attackCancel();
     * </pre>
    **/
    public void attackCancel()
    {
        active = false;
    }

    public void attackStart()
    {
        active = false; hasHit = false;
    }
    
    public void attackEnd()
    {
        active = false; hasHit = false;
    }

    /**
     * Updates the internal state of the attack.
     *
     * <p>This method is intended to be called by the game loop
     * to manage attack duration, cooldown, and other time-dependent
     * properties.
     *
     * <p>Currently, this method has no implementation.
     *
     * <p><b>Example:</b>
     * <pre>
     * attack.update();
     * </pre>
    **/
    public void update()
    {
        // TODO: Implement attack duration and cooldown management.
    }

    /**
     * Checks whether the attack hitbox intersects the target's bounds.
     *
     * <p>This method uses {@link Rectangle#intersects(Rectangle)}
     * to determine whether the two rectangular areas overlap.
     *
     * @param targetBounds the rectangular bounds of the target entity.
     * @return {@code true} if the attack hitbox intersects the target;
     *         {@code false} otherwise.
     *
     * <p><b>Example:</b>
     * <pre>
     * Rectangle enemyBounds = new Rectangle(40, 20, 30, 50);
     *
     * if (attack.checkCollision(enemyBounds)) {
     *     System.out.println("Target hit!");
     * }
     * </pre>
    **/
    public boolean checkCollision(Rectangle targetBounds)
    {
        return hitbox.intersects(targetBounds);
    }

    /**
     * Returns the name identifying this attack.
     *
     * @return the attack name.
     *
     * <p><b>Example:</b>
     * <pre>
     * String attackName = attack.getName();
     * </pre>
    **/
    public String getName()
    {
        return this.name;
    }

    /**
     * Returns the damage inflicted by this attack.
     *
     * @return the attack damage.
    **/
    public double getDamage()
    {
        return this.damage;
    }

    /**
     * Returns the rectangular hitbox of this attack.
     *
     * @return the attack hitbox.
    **/
    public Rectangle getHitbox()
    {
        return this.hitbox;
    }

    /**
     * Returns the total execution duration of this attack.
     *
     * @return the attack duration in milliseconds.
    **/
    public int getDuration()
    {
        return this.duration;
    }

    /**
     * Returns the cooldown required before this attack can be executed again.
     *
     * @return the cooldown duration in milliseconds.
    **/
    public long getCooldown()
    {
        return this.cooldown;
    }

    /**
     * Checks whether this attack is currently being executed.
     *
     * @return {@code true} if the attack is active;
     *         {@code false} otherwise.
    **/
    public boolean isActive()
    {
        return this.active;
    }

    /**
     * Checks whether this attack has already hit a target.
     *
     * @return {@code true} if the attack has registered a hit;
     *         {@code false} otherwise.
    **/
    public boolean hasHit()
    {
        return this.hasHit;
    }

    /**
     * Changes the name identifying this attack.
     *
     * @param name the new attack name.
    **/
    public void setName(String name)
    {
        this.name = name;
    }

    /**
     * Changes the damage inflicted by this attack.
     *
     * @param damage the new attack damage.
    **/
    public void setDamage(double damage)
    {
        this.damage = damage;
    }

    /**
     * Changes the active state of this attack.
     *
     * @param active {@code true} to activate the attack;
     *               {@code false} to deactivate it.
    **/
    public void setActive(boolean active)
    {
        this.active = active;
    }

    /**
     * Changes whether this attack has already hit a target.
     *
     * @param hasHit {@code true} if a target has been hit.<br>
     * @param hasHit {@code false} otherwise.
    **/
    public void setHasHit(boolean hasHit)
    {
        this.hasHit = hasHit;
    }

    /**
     * Sets the cooldown time.<p>
     * Units are nanoSeconds
     * @param cooldownTime attack's cooldown time
     */
    public void startCooldown(long cooldownTime)
    {
        System.nanoTime();
    }
}

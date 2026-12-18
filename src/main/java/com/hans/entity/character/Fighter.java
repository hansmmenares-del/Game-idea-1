package com.hans.entity.character;

import java.awt.Graphics2D;
import java.util.Map;
import javax.swing.ImageIcon;
import com.hans.entity.Entity;

/**
 * Represents an abstract combat character that extends {@link Entity}.
 * It manages combat attributes such as health, energy, defense and rage,
 * as well as its current state.
 * <p>Concrete subclasses must implement their own update and rendering logic.
 * <h2>Example</h2>
 * <p>Creating a concrete subclass:
 * <pre>{@code
 * public class Player extends Fighter {
 *     public Player(Map<String, ImageIcon[]> sprites) {
 *         super(100, 100, 50, 80, true, true, sprites, 100, 80, 50, 1, 2, 1, 1, 0);
 *     }
 *     @Override public void update() { Update player logic. }
 *     @Override public void render(Graphics2D g) { Draw player sprites. }
 * }
 * }</pre>
 * Creating and configuring a player:
 * <pre>{@code
 * Player player = new Player(sprites);
 * player.setHealth(75);
 * player.setEnergy(60);
 * player.setDefense(80);
 * player.setRageLevel(40);
 * }</pre>
 * <p>Checking combat attributes and state:
 * <pre>{@code
 * if (player.isAlive() && !player.isTired()) {
 *     player.setInRage(true);
 * }
 * System.out.println(player.getHealth());
 * }</pre>
 * @author Bahgarska
 */
public abstract class Fighter extends Entity
{
    /** Maximum health points a Fighter can have.
     * @see Class **/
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

    ////////
    private boolean facingRight = true;
    public void setFacingRight(boolean facingRight)
    {
        this.facingRight = facingRight;
    }
    ////////

    /**
     * Constructs a Fighter with the specified entity properties
     * and initial combat attributes.
     * <p>Health, energy, defense and rage level are limited to
     * their respective maximum values. A Fighter starts alive
     * unless its initial health is zero.</p>
     * <p>Example of use:</p>
     * <pre> {@code
     * Fighter fighter = new Player(
     *     100, 100, 50, 80,
     *     true, true, sprites,
     *     100, 80, 50,
     *     1, 2, 1, 1,
     *     0
     * );}
     * </pre>
     * @param x the initial horizontal position
     * @param y the initial vertical position
     * @param width the entity width
     * @param height the entity height
     * @param isActive whether the entity is active
     * @param isVisible whether the entity is visible
     * @param sprites the collection of sprite animations
     * @param health the initial health points
     * @param energy the initial energy points
     * @param defense the initial defense points
     * @param healthRecoverRate the health recovery rate
     * @param energyRecoverRate the energy recovery rate
     * @param defenseRecoverRate the defense recovery rate
     * @param rageLevelRecoverRate the rage recovery rate
     * @param rageLevel the initial rage level
     * @throws IllegalArgumentException if an invalid entity
     * dimension or position is rejected by the parent constructor
     * @see Entity#Entity(double, double, int, int, boolean, boolean, Map)
    **/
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
        setHealthRecoverRate(healthRecoverRate);
        setEnergyRecoverRate(energyRecoverRate);
        setDefenseRecoverRate(defenseRecoverRate);
        setRageLevelRecoverRate(rageLevelRecoverRate);
        setEnergy(energy);
        setDefense(defense);
        setRageLevel(rageLevel);
        setHealth(health);
    }

    /**
     * Changes the Fighter's alive state.
     *
     * <p> When set to {@code false}, the Fighter is marked as dead.
     * Its health, energy, defense and rage level are reset to zero,
     * rage mode is disabled and its tired state is activated.
     *
     * <p> Setting this parameter to {@code true} does not revive
     * a dead Fighter. Use {@link #revive()} to restore its combat
     * attributes and alive state.
     *
     * <p> Example of use:
     * <pre>{@code
     * fighter.setAlive(false);
     * System.out.println(fighter.isAlive()); // false
     * }</pre>
     * @param alive {@code true} to mark the Fighter as alive.
     * @param alive {@code false} to mark it as dead.
     * @see #revive()
     * @see #setHealth(double)
     * @see #isAlive()
     */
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

    /**
     * Changes the Fighter's tired state.
     * <p>This method can be used to manually update fatigue.
     * Normally, fatigue is determined by the energy level.</p>
     * <p>Example:</p>
     * <pre>
     * fighter.setTired(true);
     * </pre>
     * @param tired true if the Fighter is tired
     * @see #isTired()
     * @see #setEnergy(double)
    **/
    public void setTired(boolean tired)
    {
        this.tired = tired;
    }

    /**
     * Revives the Fighter and restores its initial combat attributes.
     *
     * <p> If the Fighter is already alive, this method does nothing.
     * Otherwise, it restores health, energy and defense to their
     * maximum values, resets the rage level to zero, disables rage
     * mode and clears the tired state.
     *
     * <p> Recovery rates are preserved when the Fighter dies and
     * remain unchanged after revival.
     *
     * <p> Example of use:
     *
     * <pre>{@code
     * fighter.setHealth(0);
     *
     * System.out.println(fighter.isAlive()); // false
     *
     * fighter.revive();
     *
     * System.out.println(fighter.isAlive());  // true
     * System.out.println(fighter.getHealth()); // 100.0
     * }</pre>
     *
     * @see #setAlive(boolean)
     * @see #setHealth(double)
     * @see #isAlive()
     */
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
    /**
     * Changes the Fighter's health.
     * <p>Health cannot exceed MAX_HEALTH or be negative.
     * Setting health to zero causes the Fighter to die.</p>
     * <p>To revive Fighter use {@link revive}
     * <p>Example:</p>
     * <pre>
     * fighter.setHealth(75);
     * </pre>
     * @param health the new health value
     * @see #getHealth()
     * @see #setAlive(boolean)
    **/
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

    /**
     * Changes the Fighter's energy.
     * <p>Energy cannot exceed MAX_ENERGY or be negative.
     * The Fighter becomes tired when energy reaches 10 or less.</p>
     * <p>Example:</p>
     * <pre>
     * fighter.setEnergy(50);
     * </pre>
     * @param energy the new energy value
     * @see #getEnergy()
     * @see #setTired(boolean)
    **/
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

    /**
     * Changes the Fighter's defense.
     * <p>Defense cannot exceed MAX_DEFENSE or be negative.</p>
     * <p>Example:</p>
     * <pre>
     * fighter.setDefense(80);
     * </pre>
     * @param defense the new defense value
     * @see #getDefense()
    **/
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

    /**
     * Changes the health recovery rate.
     * <p>Negative recovery rates are converted to zero.</p>
     * <p>Example:</p>
     * <pre>
     * fighter.setHealthRecoverRate(2.5);
     * </pre>
     * @param healthRecoverRate the new health recovery rate
     * @see #getHealthRecoverRate()
    **/
    public void setHealthRecoverRate(double healthRecoverRate)
    {
        if (healthRecoverRate < 0)
        {
            healthRecoverRate = 0;
        }
        this.healthRecoverRate = healthRecoverRate;
    }

    /**
     * Changes the energy recovery rate.
     * <p>Negative recovery rates are converted to zero.</p>
     * <p>Example:</p>
     * <pre>
     * fighter.setEnergyRecoverRate(3);
     * </pre>
     * @param energyRecoverRate the new energy recovery rate
     * @see #getEnergyRecoverRate()
    **/
    public void setEnergyRecoverRate(double energyRecoverRate)
    {
        if (energyRecoverRate < 0)
        {
            energyRecoverRate = 0;
        }
        this.energyRecoverRate = energyRecoverRate;
    }

    /**
     * Changes the defense recovery rate.
     * <p>Negative recovery rates are converted to zero.</p>
     * <p>Example:</p>
     * <pre>
     * fighter.setDefenseRecoverRate(1.5);
     * </pre>
     * @param defenseRecoverRate the new defense recovery rate
     * @see #getDefenseRecoverRate()
    **/
    public void setDefenseRecoverRate(double defenseRecoverRate)
    {
        if (defenseRecoverRate < 0)
        {
            defenseRecoverRate = 0;
        }
        this.defenseRecoverRate = defenseRecoverRate;
    }

    /**
     * Changes the rage level recovery rate.
     * <p>Negative recovery rates are converted to zero.</p>
     * <p>Example:</p>
     * <pre>
     * fighter.setRageLevelRecoverRate(2);
     * </pre>
     * @param rageLevelRecoverRate the new rage recovery rate
     * @see #getRageLevelRecoverRate()
    **/
    public void setRageLevelRecoverRate(double rageLevelRecoverRate)
    {
        if (rageLevelRecoverRate < 0)
        {
            rageLevelRecoverRate = 0;
        }
        this.rageLevelRecoverRate = rageLevelRecoverRate;
    }

    /**
     * Changes the Fighter's rage level.
     * <p>Rage level cannot exceed MAX_RAGELEVEL or be negative.</p>
     * <p>Example:</p>
     * <pre>
     * fighter.setRageLevel(50);
     * </pre>
     * @param rageLevel the new rage level
     * @see #getRageLevel()
     * @see #setInRage(boolean)
    **/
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

    /**
     * Changes the Fighter's rage mode.
     * <p>Rage mode represents a special combat state.
     * This method only changes the state flag; additional
     * combat bonuses should be handled by the combat system.</p>
     * <p>Example:</p>
     * <pre>
     * fighter.setInRage(true);
     * </pre>
     * @param inRage true to activate rage mode.
     * @param inRage false to deactivate it.
     * @see #isInRage()
     * @see #getRageLevel()
    **/
    public void setInRage(boolean inRage)
    {
        if (!this.alive)
        {
            return;
        }
        this.inRage = inRage;
    }

    /**
     * Returns the Fighter's current health.
     *
     * <p>Example:</p>
     * <pre>
     * double currentHealth = fighter.getHealth();
     * </pre>
     * @return the current health value
     * @see #setHealth(double)
    **/
    public double getHealth()
    {
        return this.health;
    }

    /**
     * Returns the Fighter's current energy.
     * @return the current energy value
     * @see #setEnergy(double)
    **/
    public double getEnergy()
    {
        return this.energy;
    }

    /**
     * Returns the Fighter's current defense.
     * @return the current defense value
     * @see #setDefense(double)
    **/
    public double getDefense()
    {
        return this.defense;
    }

    /**
     * Returns the health recovery rate.
     * @return the current health recovery rate
     * @see #setHealthRecoverRate(double)
    **/
    public double getHealthRecoverRate()
    {
        return this.healthRecoverRate;
    }

    /**
     * Returns the energy recovery rate.
     * @return the current energy recovery rate
     * @see #setEnergyRecoverRate(double)
    **/
    public double getEnergyRecoverRate()
    {
        return this.energyRecoverRate;
    }

    /**
     * Returns the defense recovery rate.
     * @return the current defense recovery rate
     * @see #setDefenseRecoverRate(double)
    **/
    public double getDefenseRecoverRate()
    {
        return this.defenseRecoverRate;
    }

    /**
     * Returns the rage level recovery rate.
     * @return the current rage recovery rate
     * @see #setRageLevelRecoverRate(double)
    **/
    public double getRageLevelRecoverRate()
    {
        return this.rageLevelRecoverRate;
    }

    /**
     * Returns the Fighter's current rage level.
     * @return the current rage level
     * @see #setRageLevel(double)
    **/
    public double getRageLevel()
    {
        return this.rageLevel;
    }

    /**
     * Checks whether the Fighter is currently in rage mode.
     * @return true if rage mode is active; false otherwise
     * @see #setInRage(boolean)
    **/
    public boolean isInRage()
    {
        return this.inRage;
    }

    /**
     * Checks whether the Fighter is alive.
     * @return true if the Fighter is alive; false otherwise
     * @see #setAlive(boolean)
    **/
    public boolean isAlive()
    {
        return this.alive;
    }

    /**
     * Checks whether the Fighter is tired.
     * @return true if the Fighter is tired; false otherwise
     * @see #setTired(boolean)
    **/
    public boolean isTired()
    {
        return this.tired;
    }

    /**
     * Updates the Fighter's state.
     *
     * <p>This method should contain the logic responsible
     * for updating combat attributes, movement and other
     * time-dependent behaviors.</p>
     *
     *
     * @see #render(Graphics2D)
     * @see Entity#update()
    **/
    @Override public void update(){}

    /**
     * Renders the Fighter on the screen.
     *
     * <p>This method should contain the drawing logic
     * for the Fighter's sprites and visual elements.</p>
     *
     * @param g the Graphics2D context used for rendering
     *
     * @see #update()
     * @see Entity#render(Graphics2D)
    **/
    @Override public void render(Graphics2D g)
    {
        if (!isVisible())
        {
            return;
        }
        ImageIcon sprite = getSprite("Idle", 0);
        if (sprite == null)
        {
            return;
        }
        java.awt.Image image = sprite.getImage();
        int x = (int) getX();
        int y = (int) getY();
        int width = getWidth();
        int height = getHeight();
        if (facingRight)
        {
            g.drawImage(image, x, y, width, height, null);
        } else {
            g.drawImage(
                image,
                x + width,
                y,
                x,
                y + height,
                0,
                0,
                image.getWidth(null),
                image.getHeight(null),
                null
            );
        }
    }
}

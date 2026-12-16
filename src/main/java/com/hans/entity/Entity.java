package com.hans.entity;

import java.util.Map;
import java.util.HashMap;
import javax.swing.ImageIcon;
import com.hans.errorhandler.ErrorHandler;
import java.awt.geom.Point2D;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Abstract base class representing entities in the game world.
 * <p>
 * Examples include:
 * <ul>
 *     <li>Barrels</li>
 *     <li>Characters</li>
 *     <li>NPCs</li>
 *     <li>Trees</li>
 *     <li>Birds</li>
 * </ul>
 * @author Bahgarska
**/
public abstract class Entity
{
    /**Entities X-axis position in the map. **/
    double x;
    /** Vertical position in the world. */
    double y;
    /** Entity width in pixels. */
    int width;
    /** Entity height in pixels. */
    int height;
    /** Representative <br> If true the entity is going to do something.*/
    boolean isActive;
    /** Representative <br> If true the entity is going to be seen right now.*/
    boolean isVisible;
    /**
     * It contains a KEY as a string and the value is an array of images.
     * <p>
     * Methods assoiated with this Map are:
     * @see Entity#getSprite
     * @see Entity#setSprites(String, ImageIcon[])
    **/
    private Map<String, ImageIcon[]> sprites;
    /**
     * Entity Constructor <br>
     * Constructs an Entity with the specified position,
     * dimensions, and initial visibility and activity states.
     * @param x         -> double: initial horizontal position.
     * @param y         -> double: initial vertical position.
     * @param width     -> int: entity width.
     * @param height    -> int: entity height.
     * @param isActive  -> boolean: initial activity state.
     * @param isVisible -> boolean: initial visibility state.
    **/
    public Entity(
        double x,
        double y,
        int width,
        int height,
        boolean isActive,
        boolean isVisible,
        Map<String, ImageIcon[]> sprites

    )
    {
        setX(x);
        setY(y);
        this.width = width;
        this.height = height;
        this.isActive = isActive;
        this.isVisible = isVisible;
        this.sprites = new HashMap<String, ImageIcon[]>();

    }
    public abstract void update();
    public abstract void render(Graphics2D g);

    public Rectangle getBounds()
    {
        return new Rectangle((int) x, (int) y, width, height);
    }
    
    public double getX()
    {
        return this.x;
    }
    public double getY()
    {
        return this.y;
    }
    public int getWidth()
    {
        return this.width;
    }
    public int getHeight()
    {
        return this.height;
    }
    public void setX(double x)
    {
        this.x = x;
    }
    public void setY(double y)
    {
        this.y = y;
    }
    public boolean isActive()
    {
        return this.isActive;
    }
    public boolean isVisible()
    {
        return this.isVisible;
    }
    public void setPosition(double x, double y)
    {
        this.x = x;
        this.y = y;
    }
    public Point2D.Double getPosition()
    {
        return new Point2D.Double(this.x, this.y);
    }
    public void setSprites(String description, ImageIcon[] images)
    {
        sprites.put(description,images);
    }
    /**
     * Retrieves a sprite from the specified animation.
     * @param description animation identifier.
     * @param position index of the desired image, starting at 0.
     * @return requested ImageIcon or null if the animation or index does not exist.
     * @throws IllegalArgumentException if description is null || blank.
    **/
    public ImageIcon getSprite(String description, int position)
    {
        if (description == null || description.isBlank())
        {
            throw new IllegalArgumentException(ErrorHandler.IAEgetSprite_description());
        }
        ImageIcon[] images = sprites.get(description);
        if (images == null)
        {
            return null;
        }
        if (position < 0 || position >= images.length)
        {
            return null;
        }
        return images[position];
    }
}
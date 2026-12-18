package com.hans.entity;

import java.util.Map;
import java.util.HashMap;
import java.awt.Rectangle;
import java.awt.Graphics2D;
import javax.swing.ImageIcon;
import java.awt.geom.Point2D;
import com.hans.errorhandler.ErrorHandler;

/**
 * Abstract base class representing entities in the game world.<p>
 * Examples include:<ul><li>Barrels</li><li>Characters</li><li>NPCs</li><li>Trees</li><li>Birds</li></ul>
 * @author Bahgarska
**/
public abstract class Entity
{
    /**Entities X-axis position in the map. */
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
     * Contains a KEY as a String and a VALUE as an array of images.
     * <p>Example structure:</p><pre>
     * {@code sprites = {
     *     "Enemy Face"    -> [ImageIcon1],
     *     "Enemy Idle"    -> [ImageIcon1, ImageIcon2, ImageIcon3],
     *     "Player Idle"   -> [ImageIcon1, ImageIcon2],
     *     "Player Attack" -> [ImageIcon1, ImageIcon2, ImageIcon3, ImageIcon4]
     * };
     * }</pre>
     * <p>Methods associated with this Map:</p>
     * @see Entity#getSprite()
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
        if (sprites == null) {
            this.sprites = new HashMap<String, ImageIcon[]>();
        } else {
            this.sprites = new HashMap<String, ImageIcon[]>(sprites);
        }
    }

    public abstract void update();
    public abstract void render(Graphics2D g);

    /**
     * Returns the rectangular boundaries of the entity based on its current
     * position and dimensions.
     *
     * @return a {@code Rectangle} representing the entity's bounding box, using
     * its X and Y coordinates, width, and height.
    **/
    public Rectangle getBounds()
    {
        return new Rectangle((int) x, (int) y, width, height);
    }

    /**
     * Method returns the entity hitbox.<p>
     * @return <re>
     * {@code new Rectable((int) getX(), (int) getY(), getWidth(), getHeight());}</re>
     * @see Entity#getX()
     * @see Entity#getY()
     * @see Entity#getWidth()
     * @see Entity#getHeight()
    **/
    public Rectangle getbounds()
    {
        return new Rectangle((int) getX(), (int) getY(), getWidth(), getHeight());
    }

    /**
     * Get the entity X axis position
     * @return double
    **/
    public double getX()
    {
        return this.x;
    }

    /**
     * Moves the entity along both the X and Y axes by the specified amounts.<p>
     * X axis: Positive values move right.<br>Negative values move left.<p>
     * Y axis: Positive values move down.<br>Negative values move up.
     * @param XaxisAmountOfMovement the distance to move along the X axis.
     * @param YaxisAmountOfMovement the distance to move along the Y axis.
    **/
    public void moveXY(double XaxisAmountOfMovement, double YaxisAmountOfMovement)
    {
        moveX(XaxisAmountOfMovement); moveY( YaxisAmountOfMovement);
    }

    /**
     * Moves the entity horizontally by adding the specified amount.<p>
     * Positive values move the entity to the right.<br>
     * Negative values move it to the left.
     * @param amountOfMovement the distance to move along the X axis.
    **/
    public void moveX(double amountOfMovement)
    {
        this.x += amountOfMovement;
    }

    /**
     * Moves the entity vertically by adding the specified amount.
     * <p> Positive values move the entity down.
     * <br> Negative values move it up.
     * @param amountOfMovement the distance to move along the Y axis.
    **/
    public void moveY(double amountOfMovement)
    {
        this.y += amountOfMovement;
    }
    /**
     * Get the entity Y axis position
     * @return double
    **/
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
   
    /**
     * Loads an image from the specified resource path and adds it to the
     * sprite collection, using the provided description as its key.
     * @param description the name used to identify the sprite (key).
     * @param imagePath the resource path of the image to load.
     * <p>Example usage:</p><pre>{@code setSprites("Enemy Face", "/com/hans/entity/fighter/face.png");}</pre>
    **/
    public void setSprites(String description, String imagePath)
    {
        java.net.URL imageURL = getClass().getResource(imagePath);
        if (imageURL == null)
        {
            throw new IllegalArgumentException("Image not found: " + imagePath);
        }
        sprites.put(description, new ImageIcon[] {new ImageIcon(imageURL)}
        );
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
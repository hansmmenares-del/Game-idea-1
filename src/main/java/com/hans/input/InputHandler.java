package com.hans.input;

/**
 * Stores the current state of the player's inputs.
 */
public class InputHandler
{
    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;
    private boolean attack1;
    private boolean attack2;
    private boolean attack3;
    private boolean attack1Held;
    private boolean attack2Held;
    private boolean attack3Held;
    private boolean restart;

    public boolean isUp()
    {
        return up;
    }

    public boolean isDown()
    {
        return down;
    }

    public boolean isLeft()
    {
        return left;
    }

    public boolean isRight()
    {
        return right;
    }

    public void setUp(boolean up)
    {
        this.up = up;
    }

    public void setDown(boolean down)
    {
        this.down = down;
    }

    public void setLeft(boolean left)
    {
        this.left = left;
    }

    public void setRight(boolean right)
    {
        this.right = right;
    }

    public void pressAttack1()
    {
        if (!attack1Held)
        {
            attack1 = true;
            attack1Held = true;
        }
    }

    public void releaseAttack1()
    {
        attack1Held = false;
    }

    public void pressAttack2()
    {
        if (!attack2Held)
        {
            attack2 = true;
            attack2Held = true;
        }
    }

    public void releaseAttack2()
    {
        attack2Held = false;
    }

    public void pressAttack3()
    {
        if (!attack3Held)
        {
            attack3 = true;
            attack3Held = true;
        }
    }

    public void releaseAttack3()
    {
        attack3Held = false;
    }

    public void pressRestart()
    {
        restart = true;
    }

    public boolean consumeAttack1()
    {
        boolean pressed = attack1;
        attack1 = false;
        return pressed;
    }

    public boolean consumeAttack2()
    {
        boolean pressed = attack2;
        attack2 = false;
        return pressed;
    }

    public boolean consumeAttack3()
    {
        boolean pressed = attack3;
        attack3 = false;
        return pressed;
    }

    public boolean consumeRestart()
    {
        boolean pressed = restart;
        restart = false;
        return pressed;
    }

    public void reset()
    {
        up = false;
        down = false;
        left = false;
        right = false;
        attack1 = false;
        attack2 = false;
        attack3 = false;
        attack1Held = false;
        attack2Held = false;
        attack3Held = false;
        restart = false;
    }
}
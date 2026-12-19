package com.hans.animation;

import javax.swing.ImageIcon;

/**
 * Represents a simple sprite animation using elapsed time in milliseconds.
 */
public class Animation
{
    private final ImageIcon[] frames;
    private final long frameDurationMs;
    private final boolean looping;
    private int currentFrameIndex;
    private long lastFrameTimeMs;
    private boolean finished;

    public Animation(ImageIcon[] frames, long frameDurationMs, boolean looping)
    {
        if (frames == null)
        {
            this.frames = new ImageIcon[0];
        }
        else
        {
            this.frames = new ImageIcon[frames.length];
            for (int i = 0; i < frames.length; i++)
            {
                this.frames[i] = frames[i];
            }
        }
        if (frameDurationMs < 1)
        {
            this.frameDurationMs = 1;
        }
        else
        {
            this.frameDurationMs = frameDurationMs;
        }
        this.looping = looping;
        this.currentFrameIndex = 0;
        this.lastFrameTimeMs = 0;
        this.finished = false;
    }

    public void update()
    {
        if (frames.length == 0 || finished)
        {
            return;
        }
        long now = System.currentTimeMillis();
        if (lastFrameTimeMs == 0)
        {
            lastFrameTimeMs = now;
            return;
        }
        if (now - lastFrameTimeMs >= frameDurationMs)
        {
            lastFrameTimeMs = now;
            if (frames.length == 1)
            {
                if (!looping)
                {
                    finished = true;
                }
                return;
            }
            currentFrameIndex++;
            if (currentFrameIndex >= frames.length)
            {
                if (looping)
                {
                    currentFrameIndex = 0;
                }
                else
                {
                    currentFrameIndex = frames.length - 1;
                    finished = true;
                }
            }
        }
    }

    public void reset()
    {
        currentFrameIndex = 0;
        lastFrameTimeMs = System.currentTimeMillis();
        finished = false;
    }

    public ImageIcon getCurrentFrame()
    {
        if (frames.length == 0)
        {
            return null;
        }
        if (currentFrameIndex < 0 || currentFrameIndex >= frames.length)
        {
            return null;
        }
        return frames[currentFrameIndex];
    }

    public boolean isFinished()
    {
        return finished;
    }

    public boolean isLooping()
    {
        return looping;
    }

    public int getCurrentFrameIndex()
    {
        return currentFrameIndex;
    }

    public int getFrameCount()
    {
        return frames.length;
    }
}
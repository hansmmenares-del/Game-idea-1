package com.hans.animation;

import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

/**
 * Manages named animations for a fighter.
 */
public class AnimationManager
{
    private final Map<String, Animation> animations;
    private String currentName;
    private String defaultName;

    public AnimationManager()
    {
        this.animations = new HashMap<String, Animation>();
        this.currentName = null;
        this.defaultName = "Idle";
    }

    public void addAnimation(String name, Animation animation)
    {
        if (name == null || name.isBlank() || animation == null)
        {
            return;
        }
        animations.put(name, animation);
        if (currentName == null)
        {
            currentName = name;
        }
    }

    public void setDefaultAnimation(String defaultName)
    {
        if (defaultName != null && !defaultName.isBlank())
        {
            this.defaultName = defaultName;
        }
    }

    public void play(String name)
    {
        String targetName = resolveAnimationName(name);
        if (targetName == null)
        {
            return;
        }
        if (targetName.equals(currentName))
        {
            return;
        }
        currentName = targetName;
        Animation animation = animations.get(currentName);
        if (animation != null)
        {
            animation.reset();
        }
    }

    public void forcePlay(String name)
    {
        String targetName = resolveAnimationName(name);
        if (targetName == null)
        {
            return;
        }
        currentName = targetName;
        Animation animation = animations.get(currentName);
        if (animation != null)
        {
            animation.reset();
        }
    }

    public void update()
    {
        if (currentName == null)
        {
            return;
        }
        Animation current = animations.get(currentName);
        if (current == null)
        {
            return;
        }
        current.update();
        if (!current.isLooping() && current.isFinished())
        {
            if (!currentName.equals(defaultName) && animations.containsKey(defaultName))
            {
                currentName = defaultName;
                Animation fallback = animations.get(defaultName);
                if (fallback != null)
                {
                    fallback.reset();
                }
            }
        }
    }

    public ImageIcon getCurrentFrame()
    {
        if (currentName != null)
        {
            Animation current = animations.get(currentName);
            if (current != null)
            {
                ImageIcon frame = current.getCurrentFrame();
                if (frame != null)
                {
                    return frame;
                }
            }
        }
        Animation fallback = animations.get(defaultName);
        if (fallback != null)
        {
            return fallback.getCurrentFrame();
        }
        return null;
    }

    public String getCurrentAnimationName()
    {
        return currentName;
    }

    public boolean hasAnimation(String name)
    {
        if (name == null || name.isBlank())
        {
            return false;
        }
        return animations.containsKey(name);
    }

    private String resolveAnimationName(String name)
    {
        if (name != null && animations.containsKey(name))
        {
            return name;
        }
        if (defaultName != null && animations.containsKey(defaultName))
        {
            return defaultName;
        }
        return null;
    }
}
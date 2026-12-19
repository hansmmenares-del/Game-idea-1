package com.hans.input;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 * Registers Swing key bindings for Player 1 controls.
 */
public class KeyBindings
{
    public static final int PLAYER1_UP = KeyEvent.VK_W;
    public static final int PLAYER1_LEFT = KeyEvent.VK_A;
    public static final int PLAYER1_DOWN = KeyEvent.VK_S;
    public static final int PLAYER1_RIGHT = KeyEvent.VK_D;
    public static final int PLAYER1_ATTACK_1 = KeyEvent.VK_N;
    public static final int PLAYER1_ATTACK_2 = KeyEvent.VK_M;
    public static final int PLAYER1_ATTACK_3 = KeyEvent.VK_SPACE;
    public static final int RESTART_MATCH = KeyEvent.VK_R;

    private void bind(
        JComponent component,
        int keyCode,
        boolean onKeyRelease,
        String actionName,
        AbstractAction action)
    {
        KeyStroke keyStroke = KeyStroke.getKeyStroke(keyCode, 0, onKeyRelease);
        component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(keyStroke, actionName);
        component.getActionMap().put(actionName, action);
    }

    public KeyBindings(
        JComponent component,
        InputHandler input
    )
    {
        bind(
            component,
            PLAYER1_UP,
            false,
            "upPressed",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.setUp(true);
                }
            }
        );
        bind(
            component,
            PLAYER1_UP,
            true,
            "upReleased",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.setUp(false);
                }
            }
        );
        bind(
            component,
            PLAYER1_LEFT,
            false,
            "leftPressed",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.setLeft(true);
                }
            }
        );
        bind(
            component,
            PLAYER1_LEFT,
            true,
            "leftReleased",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.setLeft(false);
                }
            }
        );
        bind(
            component,
            PLAYER1_DOWN,
            false,
            "downPressed",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.setDown(true);
                }
            }
        );
        bind(
            component,
            PLAYER1_DOWN,
            true,
            "downReleased",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.setDown(false);
                }
            }
        );
        bind(
            component,
            PLAYER1_RIGHT,
            false,
            "rightPressed",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.setRight(true);
                }
            }
        );
        bind(
            component,
            PLAYER1_RIGHT,
            true,
            "rightReleased",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.setRight(false);
                }
            }
        );
        bind(
            component,
            PLAYER1_ATTACK_1,
            false,
            "attack1Pressed",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.pressAttack1();
                }
            }
        );
        bind(
            component,
            PLAYER1_ATTACK_1,
            true,
            "attack1Released",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.releaseAttack1();
                }
            }
        );
        bind(
            component,
            PLAYER1_ATTACK_2,
            false,
            "attack2Pressed",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.pressAttack2();
                }
            }
        );
        bind(
            component,
            PLAYER1_ATTACK_2,
            true,
            "attack2Released",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.releaseAttack2();
                }
            }
        );
        bind(
            component,
            PLAYER1_ATTACK_3,
            false,
            "attack3Pressed",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.pressAttack3();
                }
            }
        );
        bind(
            component,
            PLAYER1_ATTACK_3,
            true,
            "attack3Released",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.releaseAttack3();
                }
            }
        );
        bind(
            component,
            RESTART_MATCH,
            false,
            "restartPressed",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e)
                {
                    input.pressRestart();
                }
            }
        );
    }
}
package com.hans.render;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.Timer;

import com.hans.animation.Animation;
import com.hans.animation.AnimationManager;
import com.hans.combat.Attack;
import com.hans.core.GameState;
import com.hans.entity.character.Fighter;
import com.hans.entity.character.nofunners.NoFunner;
import com.hans.entity.character.nogunners.NoGunners;
import com.hans.input.InputHandler;
import com.hans.input.KeyBindings;

/**
 * Main game panel hosting the update loop, AI, combat checks and rendering.
 */
public class GamePanel extends JPanel
{
    private static final int PANEL_WIDTH = 960;
    private static final int PANEL_HEIGHT = 540;
    private static final int FLOOR_Y = 436;
    private static final int FEET_BASELINE_Y = 76;
    private static final int GROUND_Y = FLOOR_Y - FEET_BASELINE_Y;
    private static final int FIGHTER_WIDTH = 96;
    private static final int FIGHTER_HEIGHT = 80;
    private static final int PLAYER1_START_X = 260;
    private static final int PLAYER2_START_X = 604;
    private static final int TIMER_DELAY_MS = 16;

    private static final double PLAYER_SPEED = 4.0;
    private static final double AI_SPEED = 3.0;
    private static final double JUMP_VELOCITY = -12.0;
    private static final double GRAVITY = 0.65;
    private static final double FAST_FALL_GRAVITY = 1.1;

    private static final int AI_IDLE = 0;
    private static final int AI_APPROACH = 1;
    private static final int AI_RETREAT = 2;
    private static final int AI_MOVE_LEFT = 3;
    private static final int AI_MOVE_RIGHT = 4;

    private NoFunner player1;
    private NoGunners player2;
    private InputHandler input;
    private Timer gameTimer;
    private GameState gameState;

    private Random random;
    private int aiMoveState;
    private long aiNextMoveChangeMs;
    private long aiNextAttackTimeMs;

    private String lastCombatMessage;
    private long lastCombatMessageUntilMs;

    public GamePanel() throws IOException
    {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(Color.WHITE);
        setFocusable(true);

        input = new InputHandler();
        new KeyBindings(this, input);
        random = new Random();
        gameState = GameState.RUNNING;
        lastCombatMessage = "";
        lastCombatMessageUntilMs = 0;

        Map<String, ImageIcon[]> sprites1 = createCharacterSprites("character_1");
        Map<String, ImageIcon[]> sprites2 = createCharacterSprites("character_2");

        player1 = new NoFunner(
            PLAYER1_START_X, GROUND_Y, FIGHTER_WIDTH, FIGHTER_HEIGHT,
            true, true,
            sprites1,
            100, 100, 100,
            0, 0, 0, 0, 0
        );

        player2 = new NoGunners(
            PLAYER2_START_X, GROUND_Y, FIGHTER_WIDTH, FIGHTER_HEIGHT,
            true, true,
            sprites2,
            100, 100, 100,
            0, 0, 0, 0, 0
        );

        player1.setFacingRight(true);
        player2.setFacingRight(false);

        configureAnimations(player1, sprites1);
        configureAnimations(player2, sprites2);

        scheduleInitialAiTimers();

        gameTimer = new Timer(TIMER_DELAY_MS, new ActionListener() {
            @Override public void actionPerformed(ActionEvent e)
            {
                updateGame();
                repaint();
            }
        });
        gameTimer.start();
        requestFocusInWindow();
    }

    @Override public void removeNotify()
    {
        if (gameTimer != null)
        {
            gameTimer.stop();
        }
        super.removeNotify();
    }

    private void updateGame()
    {
        if (gameState == GameState.RUNNING)
        {
            updatePlayer1();
            updatePlayer2AI();

            player1.update();
            player2.update();

            resolveAttackCollision(player1, player2);
            resolveAttackCollision(player2, player1);

            if (!player2.isAlive())
            {
                gameState = GameState.PLAYER1_WIN;
            }
            else if (!player1.isAlive())
            {
                gameState = GameState.PLAYER2_WIN;
            }
        }
        else
        {
            input.consumeAttack1();
            input.consumeAttack2();
            input.consumeAttack3();
            player1.update();
            player2.update();
            if (input.consumeRestart())
            {
                resetMatch();
            }
        }
    }

    private void updatePlayer1()
    {
        if (!player1.isAlive())
        {
            return;
        }

        double moveDirection = 0;
        if (input.isLeft())
        {
            moveDirection -= 1;
        }
        if (input.isRight())
        {
            moveDirection += 1;
        }

        double speed = PLAYER_SPEED;
        if (player1.isAttacking())
        {
            speed = PLAYER_SPEED * 0.5;
        }

        if (moveDirection != 0)
        {
            player1.moveX(moveDirection * speed);
            if (!player1.isAttacking())
            {
                if (moveDirection > 0)
                {
                    player1.setFacingRight(true);
                }
                else
                {
                    player1.setFacingRight(false);
                }
            }
        }

        if (input.isUp() && player1.isOnGround())
        {
            player1.setVelocityY(JUMP_VELOCITY);
            player1.setOnGround(false);
        }

        if (!player1.isOnGround())
        {
            double gravityToApply = GRAVITY;
            if (input.isDown())
            {
                gravityToApply = FAST_FALL_GRAVITY;
            }
            player1.setVelocityY(player1.getVelocityY() + gravityToApply);
            player1.moveY(player1.getVelocityY());
        }

        boolean attack1Pressed = input.consumeAttack1();
        boolean attack2Pressed = input.consumeAttack2();
        boolean attack3Pressed = input.consumeAttack3();

        if (attack1Pressed)
        {
            player1.startAttack(0);
        }
        else if (attack2Pressed)
        {
            player1.startAttack(1);
        }
        else if (attack3Pressed)
        {
            player1.startAttack(2);
        }

        clampFighterToArena(player1);

        if (!player1.isAttacking())
        {
            if (moveDirection != 0 && player1.isOnGround())
            {
                player1.playAnimation("Walk");
            }
            else
            {
                player1.playAnimation("Idle");
            }
        }
    }

    private void updatePlayer2AI()
    {
        if (!player2.isAlive() || !player1.isAlive())
        {
            aiMoveState = AI_IDLE;
            return;
        }

        long now = System.currentTimeMillis();
        double p1CenterX = player1.getX() + (player1.getWidth() / 2.0);
        double p2CenterX = player2.getX() + (player2.getWidth() / 2.0);
        double deltaX = p1CenterX - p2CenterX;
        double absDistance = Math.abs(deltaX);

        if (!player2.isAttacking())
        {
            player2.setFacingRight(deltaX >= 0);
        }

        int panelWidth = getEffectivePanelWidth();
        boolean atLeftWall = player2.getX() <= 0;
        boolean atRightWall = player2.getX() + player2.getWidth() >= panelWidth;

        if (now >= aiNextMoveChangeMs
            || (atLeftWall && aiMoveState == AI_MOVE_LEFT)
            || (atRightWall && aiMoveState == AI_MOVE_RIGHT))
        {
            chooseNextAiMoveState(absDistance);
            aiNextMoveChangeMs = now + 450 + random.nextInt(750);
        }

        double moveX = 0;
        if (!player2.isAttacking())
        {
            if (aiMoveState == AI_APPROACH)
            {
                if (absDistance > 52)
                {
                    if (deltaX >= 0)
                    {
                        moveX = AI_SPEED;
                    }
                    else
                    {
                        moveX = -AI_SPEED;
                    }
                }
            }
            else if (aiMoveState == AI_RETREAT)
            {
                if (deltaX >= 0)
                {
                    moveX = -AI_SPEED;
                }
                else
                {
                    moveX = AI_SPEED;
                }
            }
            else if (aiMoveState == AI_MOVE_LEFT)
            {
                moveX = -AI_SPEED;
            }
            else if (aiMoveState == AI_MOVE_RIGHT)
            {
                moveX = AI_SPEED;
            }
        }

        if (moveX != 0)
        {
            player2.moveX(moveX);
        }

        if (!player2.isOnGround())
        {
            player2.setVelocityY(player2.getVelocityY() + GRAVITY);
            player2.moveY(player2.getVelocityY());
        }

        if (!player2.isAttacking() && now >= aiNextAttackTimeMs)
        {
            int chance = random.nextInt(100);
            if (absDistance <= 115 || (absDistance <= 155 && chance < 15))
            {
                int attackChoice = chooseRandomAiAttack();
                if (player2.startAttack(attackChoice))
                {
                    aiNextAttackTimeMs = now + 900 + random.nextInt(1300);
                }
                else
                {
                    aiNextAttackTimeMs = now + 250 + random.nextInt(250);
                }
            }
            else
            {
                aiNextAttackTimeMs = now + 250 + random.nextInt(300);
            }
        }

        clampFighterToArena(player2);

        if (!player2.isAttacking())
        {
            if (moveX != 0 && player2.isOnGround())
            {
                player2.playAnimation("Walk");
            }
            else
            {
                player2.playAnimation("Idle");
            }
        }
    }

    private void chooseNextAiMoveState(double absDistance)
    {
        int roll = random.nextInt(100);
        if (absDistance > 160)
        {
            if (roll < 55)
            {
                aiMoveState = AI_APPROACH;
            }
            else if (roll < 70)
            {
                aiMoveState = AI_MOVE_LEFT;
            }
            else if (roll < 85)
            {
                aiMoveState = AI_MOVE_RIGHT;
            }
            else
            {
                aiMoveState = AI_IDLE;
            }
        }
        else if (absDistance < 70)
        {
            if (roll < 35)
            {
                aiMoveState = AI_RETREAT;
            }
            else if (roll < 65)
            {
                aiMoveState = AI_IDLE;
            }
            else if (roll < 80)
            {
                aiMoveState = AI_APPROACH;
            }
            else if (roll < 90)
            {
                aiMoveState = AI_MOVE_LEFT;
            }
            else
            {
                aiMoveState = AI_MOVE_RIGHT;
            }
        }
        else
        {
            if (roll < 30)
            {
                aiMoveState = AI_APPROACH;
            }
            else if (roll < 55)
            {
                aiMoveState = AI_RETREAT;
            }
            else if (roll < 80)
            {
                aiMoveState = AI_IDLE;
            }
            else if (roll < 90)
            {
                aiMoveState = AI_MOVE_LEFT;
            }
            else
            {
                aiMoveState = AI_MOVE_RIGHT;
            }
        }
    }

    private int chooseRandomAiAttack()
    {
        int roll = random.nextInt(100);
        if (roll < 50)
        {
            return 0;
        }
        if (roll < 80)
        {
            return 1;
        }
        return 2;
    }

    private void resolveAttackCollision(Fighter attacker, Fighter defender)
    {
        if (!attacker.isAlive() || !defender.isAlive())
        {
            return;
        }
        Attack activeAttack = attacker.getActiveAttack();
        if (activeAttack == null)
        {
            return;
        }
        if (!activeAttack.isActive() || activeAttack.hasHit())
        {
            return;
        }

        activeAttack.positionHitbox(
            attacker.getX(),
            attacker.getY(),
            attacker.getWidth(),
            attacker.getHeight(),
            attacker.isFacingRight()
        );

        Rectangle defenderBounds = defender.getBounds();
        if (activeAttack.checkCollision(defenderBounds))
        {
            activeAttack.setHasHit(true);
            defender.takeDamage(activeAttack.getDamage());

            double knockback = 12.0;
            if (activeAttack.getDamage() >= 18.0)
            {
                knockback = 24.0;
            }
            else if (activeAttack.getDamage() >= 12.0)
            {
                knockback = 18.0;
            }

            if (attacker.isFacingRight())
            {
                defender.moveX(knockback);
            }
            else
            {
                defender.moveX(-knockback);
            }
            clampFighterToArena(defender);

            lastCombatMessage = activeAttack.getName() + " (-" + (int) activeAttack.getDamage() + ")";
            lastCombatMessageUntilMs = System.currentTimeMillis() + 700;
        }
    }

    private void clampFighterToArena(Fighter fighter)
    {
        int panelWidth = getEffectivePanelWidth();
        double x = fighter.getX();
        if (x < 0)
        {
            x = 0;
        }
        double maxX = panelWidth - fighter.getWidth();
        if (x > maxX)
        {
            x = maxX;
        }
        fighter.setX(x);

        double y = fighter.getY();
        if (y < 0)
        {
            y = 0;
            if (fighter.getVelocityY() < 0)
            {
                fighter.setVelocityY(0);
            }
        }
        if (y >= GROUND_Y)
        {
            y = GROUND_Y;
            fighter.setVelocityY(0);
            fighter.setOnGround(true);
        }
        fighter.setY(y);
    }

    private int getEffectivePanelWidth()
    {
        int panelWidth = getWidth();
        if (panelWidth <= 0)
        {
            return PANEL_WIDTH;
        }
        return panelWidth;
    }

    private void resetMatch()
    {
        player1.setAlive(false);
        player1.revive();
        player1.setPosition(PLAYER1_START_X, GROUND_Y);
        player1.setFacingRight(true);
        player1.resetCombatState();

        player2.setAlive(false);
        player2.revive();
        player2.setPosition(PLAYER2_START_X, GROUND_Y);
        player2.setFacingRight(false);
        player2.resetCombatState();

        input.reset();
        gameState = GameState.RUNNING;
        lastCombatMessage = "";
        lastCombatMessageUntilMs = 0;
        scheduleInitialAiTimers();
    }

    private void scheduleInitialAiTimers()
    {
        long now = System.currentTimeMillis();
        aiMoveState = AI_IDLE;
        aiNextMoveChangeMs = now + 500 + random.nextInt(500);
        aiNextAttackTimeMs = now + 1000 + random.nextInt(800);
    }

    private void configureAnimations(Fighter fighter, Map<String, ImageIcon[]> sprites)
    {
        AnimationManager manager = fighter.getAnimationManager();
        manager.setDefaultAnimation("Idle");

        ImageIcon[] idleFrames = sprites.get("Idle");
        if (idleFrames != null)
        {
            manager.addAnimation("Idle", new Animation(idleFrames, 250, true));
        }

        ImageIcon[] walkFrames = sprites.get("Walk");
        if (walkFrames != null)
        {
            manager.addAnimation("Walk", new Animation(walkFrames, 140, true));
        }

        for (int i = 0; i < 3; i++)
        {
            String key = "Attack" + (i + 1);
            ImageIcon[] attackFrames = sprites.get(key);
            Attack attack = fighter.getAttack(i);
            long durationMs = 200;
            if (attack != null)
            {
                durationMs = attack.getDuration();
            }
            if (attackFrames != null)
            {
                manager.addAnimation(key, new Animation(attackFrames, durationMs, false));
            }
        }

        manager.forcePlay("Idle");
    }

    private Map<String, ImageIcon[]> createCharacterSprites(String character) throws IOException
    {
        String bodyPath = "/com/hans/entity/sprites/" + character + "/body/";

        BufferedImage leftFoot = loadImage(bodyPath + "left_foot.png");
        BufferedImage rightFoot = loadImage(bodyPath + "right_foot.png");
        BufferedImage torso = loadImage(bodyPath + "torso.png");
        BufferedImage leftHand = loadImage(bodyPath + "left_hand.png");
        BufferedImage rightHand = loadImage(bodyPath + "right_hand.png");
        BufferedImage head = loadImage(bodyPath + "rage_head.png");

        BufferedImage idle = composeBodyFrame(
            leftFoot, 17, 66,
            rightFoot, 41, 66,
            torso, 23, 40,
            leftHand, 26, 40,
            rightHand, 50, 40,
            head, 22, 11
        );

        BufferedImage walk1 = composeBodyFrame(
            leftFoot, 13, 66,
            rightFoot, 45, 66,
            torso, 23, 39,
            leftHand, 25, 39,
            rightHand, 51, 39,
            head, 22, 10
        );

        BufferedImage walk2 = composeBodyFrame(
            leftFoot, 21, 66,
            rightFoot, 37, 66,
            torso, 23, 41,
            leftHand, 27, 41,
            rightHand, 49, 41,
            head, 22, 12
        );

        BufferedImage jabSprite = loadOptionalImage(
            "/com/hans/entity/sprites/" + character + "/attacks/jab.png"
        );
        if (jabSprite == null)
        {
            jabSprite = composeBodyFrame(
                leftFoot, 17, 66,
                rightFoot, 41, 66,
                torso, 26, 40,
                leftHand, 26, 42,
                rightHand, 68, 40,
                head, 25, 11
            );
        }

        BufferedImage hookSprite = composeBodyFrame(
            leftFoot, 15, 66,
            rightFoot, 43, 66,
            torso, 28, 40,
            leftHand, 21, 44,
            rightHand, 70, 35,
            head, 26, 11
        );

        BufferedImage kickSprite = composeBodyFrame(
            leftFoot, 17, 66,
            rightFoot, 65, 52,
            torso, 20, 40,
            leftHand, 22, 42,
            rightHand, 46, 40,
            head, 19, 11
        );

        Map<String, ImageIcon[]> sprites = new HashMap<String, ImageIcon[]>();
        sprites.put("Idle", new ImageIcon[] { new ImageIcon(idle) });
        sprites.put("Walk", new ImageIcon[] { new ImageIcon(walk1), new ImageIcon(walk2) });
        sprites.put("Attack1", new ImageIcon[] { new ImageIcon(jabSprite) });
        sprites.put("Attack2", new ImageIcon[] { new ImageIcon(hookSprite) });
        sprites.put("Attack3", new ImageIcon[] { new ImageIcon(kickSprite) });
        return sprites;
    }

    private BufferedImage composeBodyFrame(
        BufferedImage leftFoot, int leftFootX, int leftFootY,
        BufferedImage rightFoot, int rightFootX, int rightFootY,
        BufferedImage torso, int torsoX, int torsoY,
        BufferedImage leftHand, int leftHandX, int leftHandY,
        BufferedImage rightHand, int rightHandX, int rightHandY,
        BufferedImage head, int headX, int headY)
    {
        BufferedImage canvas = new BufferedImage(
            FIGHTER_WIDTH, FIGHTER_HEIGHT, BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g = canvas.createGraphics();
        g.drawImage(leftFoot, leftFootX, leftFootY, null);
        g.drawImage(rightFoot, rightFootX, rightFootY, null);
        g.drawImage(torso, torsoX, torsoY, null);
        g.drawImage(leftHand, leftHandX, leftHandY, null);
        g.drawImage(rightHand, rightHandX, rightHandY, null);
        g.drawImage(head, headX, headY, null);
        g.dispose();
        return canvas;
    }

    private BufferedImage loadImage(String path) throws IOException
    {
        URL resource = getClass().getResource(path);
        if (resource == null)
        {
            throw new IOException("Sprite not found: " + path);
        }
        return ImageIO.read(resource);
    }

    private BufferedImage loadOptionalImage(String path)
    {
        URL resource = getClass().getResource(path);
        if (resource == null)
        {
            return null;
        }
        try
        {
            return ImageIO.read(resource);
        }
        catch (IOException e)
        {
            return null;
        }
    }

    @Override protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        int width = getEffectivePanelWidth();
        int height = getHeight();
        if (height <= 0)
        {
            height = PANEL_HEIGHT;
        }

        // Draw floor surface and baseline
        g2.setColor(new Color(235, 235, 235));
        g2.fillRect(0, FLOOR_Y, width, height - FLOOR_Y);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(0, FLOOR_Y, width, FLOOR_Y);

        // Draw fighters
        player1.render(g2);
        player2.render(g2);

        // Draw active attack hitbox feedback
        drawAttackEffect(g2, player1, new Color(40, 120, 255));
        drawAttackEffect(g2, player2, new Color(255, 0, 96));

        // Draw HUD
        drawHud(g2, width);

        // Draw controls hint
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        String controlsText = "A/D: Move  |  W: Jump  |  S: Fast Fall  |  N/M/SPACE: Attacks  |  R: Restart";
        FontMetrics fmControls = g2.getFontMetrics();
        int controlsX = (width - fmControls.stringWidth(controlsText)) / 2;
        g2.drawString(controlsText, controlsX, height - 20);

        if (gameState != GameState.RUNNING)
        {
            drawEndBanner(g2, width, height);
        }

        g2.dispose();
    }

    private void drawAttackEffect(Graphics2D g2, Fighter fighter, Color color)
    {
        Attack activeAttack = fighter.getActiveAttack();
        if (activeAttack == null || !activeAttack.isActive())
        {
            return;
        }
        Rectangle box = activeAttack.getHitbox();
        if (box == null)
        {
            return;
        }
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 70));
        g2.fillRect(box.x, box.y, box.width, box.height);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 190));
        g2.setStroke(new BasicStroke(1));
        g2.drawRect(box.x, box.y, box.width, box.height);
    }

    private void drawHud(Graphics2D g2, int width)
    {
        int barWidth = 340;
        int barHeight = 22;
        int barY = 26;
        int leftBarX = 30;
        int rightBarX = width - 30 - barWidth;

        // Player 1 health bar
        double p1Ratio = player1.getHealth() / 100.0;
        int p1FillWidth = (int) (barWidth * p1Ratio);
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(leftBarX, barY, barWidth, barHeight);
        g2.setColor(getHealthColor(p1Ratio, new Color(40, 170, 90)));
        g2.fillRect(leftBarX, barY, p1FillWidth, barHeight);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(leftBarX, barY, barWidth, barHeight);

        // Player 2 health bar (fills right-to-left)
        double p2Ratio = player2.getHealth() / 100.0;
        int p2FillWidth = (int) (barWidth * p2Ratio);
        int p2FillX = rightBarX + (barWidth - p2FillWidth);
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(rightBarX, barY, barWidth, barHeight);
        g2.setColor(getHealthColor(p2Ratio, new Color(255, 0, 96)));
        g2.fillRect(p2FillX, barY, p2FillWidth, barHeight);
        g2.setColor(Color.BLACK);
        g2.drawRect(rightBarX, barY, barWidth, barHeight);

        // Labels
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.setColor(Color.BLACK);
        String p1Label = "P1 (NoFunner)  " + (int) Math.ceil(player1.getHealth()) + " / 100";
        g2.drawString(p1Label, leftBarX, barY + barHeight + 18);

        String p2Label = "P2 AI (NoGunners)  " + (int) Math.ceil(player2.getHealth()) + " / 100";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(p2Label, rightBarX + barWidth - fm.stringWidth(p2Label), barY + barHeight + 18);

        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        FontMetrics fmVs = g2.getFontMetrics();
        String vsText = "VS";
        g2.drawString(vsText, (width - fmVs.stringWidth(vsText)) / 2, barY + barHeight - 2);

        if (System.currentTimeMillis() < lastCombatMessageUntilMs && !lastCombatMessage.isEmpty())
        {
            g2.setFont(new Font("SansSerif", Font.BOLD, 15));
            FontMetrics fmMsg = g2.getFontMetrics();
            int msgX = (width - fmMsg.stringWidth(lastCombatMessage)) / 2;
            g2.setColor(new Color(180, 30, 30));
            g2.drawString(lastCombatMessage, msgX, barY + barHeight + 48);
        }
    }

    private Color getHealthColor(double ratio, Color normalColor)
    {
        if (ratio <= 0.25)
        {
            return new Color(210, 40, 40);
        }
        return normalColor;
    }

    private void drawEndBanner(Graphics2D g2, int width, int height)
    {
        int boxWidth = 420;
        int boxHeight = 110;
        int boxX = (width - boxWidth) / 2;
        int boxY = (height - boxHeight) / 2 - 40;

        g2.setColor(new Color(0, 0, 0, 200));
        g2.fillRect(boxX, boxY, boxWidth, boxHeight);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(boxX, boxY, boxWidth, boxHeight);

        String title = "PLAYER 1 WINS!";
        if (gameState == GameState.PLAYER2_WIN)
        {
            title = "PLAYER 2 (AI) WINS!";
        }
        g2.setFont(new Font("SansSerif", Font.BOLD, 28));
        FontMetrics fmTitle = g2.getFontMetrics();
        g2.drawString(title, (width - fmTitle.stringWidth(title)) / 2, boxY + 48);

        String subtitle = "Press R to restart";
        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        FontMetrics fmSub = g2.getFontMetrics();
        g2.drawString(subtitle, (width - fmSub.stringWidth(subtitle)) / 2, boxY + 82);
    }
}
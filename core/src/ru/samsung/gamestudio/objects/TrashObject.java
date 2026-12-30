package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.Difficulty;
import ru.samsung.gamestudio.GameSettings;

import java.util.Random;

public class TrashObject extends GameObject {

    private static final int paddingHorizontal = 30;
    private static final Random SHARED_RANDOM = new Random();

    private int livesLeft;
    private final int maxLives;

    public TrashObject(int width, int height, String texturePath, World world) {
        this(width, height, texturePath, world, Difficulty.EASY);
    }

    public TrashObject(int width, int height, String texturePath, World world, Difficulty difficulty) {
        super(
                texturePath,
                width / 2 + paddingHorizontal + SHARED_RANDOM.nextInt(
                        Math.max(1, GameSettings.SCREEN_WIDTH - 2 * paddingHorizontal - width)
                ),
                GameSettings.SCREEN_HEIGHT + height / 2,
                width, height,
                GameSettings.TRASH_BIT,
                world
        );

        boolean isHard = difficulty == Difficulty.HARD;
        float velocity = isHard ? GameSettings.HARD_TRASH_VELOCITY : GameSettings.EASY_TRASH_VELOCITY;
        body.setLinearVelocity(new Vector2(0, -velocity));

        maxLives = isHard ? GameSettings.HARD_TRASH_LIVES : GameSettings.EASY_TRASH_LIVES;
        livesLeft = maxLives;
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (maxLives > 1 && livesLeft < maxLives) {
            batch.setColor(1f, 0.55f, 0.55f, 1f);
            super.draw(batch);
            batch.setColor(Color.WHITE);
            return;
        }
        super.draw(batch);
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    @Override
    public void hit() {
        if (livesLeft > 0) {
            livesLeft -= 1;
        }
    }
}

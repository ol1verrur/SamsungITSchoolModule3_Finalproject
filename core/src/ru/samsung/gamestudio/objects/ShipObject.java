package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.Difficulty;
import ru.samsung.gamestudio.GameSettings;

public class ShipObject extends GameObject {

    long lastShotTime;
    int livesLeft;
    private long invulnerableUntil = 0L;
    private int shootingCoolDownMs = GameSettings.EASY_SHOOTING_COOL_DOWN;

    public ShipObject(int x, int y, int width, int height, String texturePath, World world) {
        super(texturePath, x, y, width, height, GameSettings.SHIP_BIT, world);
        body.setLinearDamping(10);
        livesLeft = 3;
    }

    public void configureForDifficulty(Difficulty difficulty) {
        if (difficulty == Difficulty.HARD) {
            shootingCoolDownMs = GameSettings.HARD_SHOOTING_COOL_DOWN;
        } else {
            shootingCoolDownMs = GameSettings.EASY_SHOOTING_COOL_DOWN;
        }
    }

    public boolean isInvulnerable() {
        return TimeUtils.millis() < invulnerableUntil;
    }

    public int getLiveLeft() {
        return livesLeft;
    }

    @Override
    public void draw(SpriteBatch batch) {
        putInFrame();
        if (isInvulnerable()) {
            long phase = (TimeUtils.millis() / 90L) % 2L;
            if (phase == 0L) {
                batch.setColor(1f, 1f, 1f, 0.45f);
                super.draw(batch);
                batch.setColor(1f, 1f, 1f, 1f);
                return;
            }
        }
        super.draw(batch);
    }

    public void move(Vector3 vector3) {
        body.applyForceToCenter(new Vector2(
                        (vector3.x - getX()) * GameSettings.SHIP_FORCE_RATIO,
                        (vector3.y - getY()) * GameSettings.SHIP_FORCE_RATIO),
                true
        );
    }

    private void putInFrame() {
        if (getY() > (GameSettings.SCREEN_HEIGHT / 2f - height / 2f)) {
            setY((int) (GameSettings.SCREEN_HEIGHT / 2f - height / 2f));
        }
        if (getY() <= (height / 2f)) {
            setY(height / 2);
        }
        if (getX() < (-width / 2f)) {
            setX(GameSettings.SCREEN_WIDTH);
        }
        if (getX() > (GameSettings.SCREEN_WIDTH + width / 2f)) {
            setX(0);
        }
    }

    public boolean needToShoot() {
        long now = TimeUtils.millis();
        if (now - lastShotTime >= shootingCoolDownMs) {
            lastShotTime = now;
            return true;
        }
        return false;
    }

    @Override
    public void hit() {
        if (isInvulnerable()) {
            return;
        }
        livesLeft -= 1;
        invulnerableUntil = TimeUtils.millis() + GameSettings.SHIP_INVULNERABILITY_MS;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }
}

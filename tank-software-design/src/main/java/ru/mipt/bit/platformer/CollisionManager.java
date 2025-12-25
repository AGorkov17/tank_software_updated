package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.Rectangle;

import java.util.Collection;
import java.util.List;

/**
 * Handles bullet collisions and tank damage.
 */
public class CollisionManager {

    private static final int BULLET_DAMAGE = 20;

    public void handleCollisions(
            Level level,
            List<GameObject> obstacles,
            List<Bullet> bullets,
            List<Tank> tanks,
            Collection<Bullet> bulletsToRemove,
            GameModel model
    ) {
        for (Bullet bullet : bullets) {
            if (isBulletOutOfBounds(level, bullet)) {
                bulletsToRemove.add(bullet);
                continue;
            }
            if (isBulletBlockedByObstacle(bullet, obstacles)) {
                bulletsToRemove.add(bullet);
                continue;
            }
            Tank hitTank = findHitTank(bullet, tanks);
            if (hitTank != null) {
                applyDamage(hitTank, model);
                bulletsToRemove.add(bullet);
            }
        }
    }

    public void applyDamage(Tank tank, GameModel model) {
        tank.damage(BULLET_DAMAGE);
        if (tank.getHealth() <= 0) {
            model.handleTankDeath(tank);
        }
    }

    private boolean isBulletBlockedByObstacle(Bullet bullet, List<GameObject> obstacles) {
        for (GameObject obstacle : obstacles) {
            if (bullet.getBounds().overlaps(obstacle.getBounds())) {
                return true;
            }
        }
        return false;
    }

    private Tank findHitTank(Bullet bullet, List<Tank> tanks) {
        for (Tank tank : tanks) {
            if (tank == bullet.getOwner()) {
                continue;
            }
            if (bullet.getBounds().overlaps(tank.getBounds())) {
                return tank;
            }
        }
        return null;
    }

    private boolean isBulletOutOfBounds(Level level, Bullet bullet) {
        Rectangle bounds = bullet.getBounds();
        float width = level.getWidth() * GameObject.getTileWidth();
        float height = level.getHeight() * GameObject.getTileHeight();
        return bounds.x < 0 || bounds.y < 0
                || bounds.x + bounds.width > width
                || bounds.y + bounds.height > height;
    }
}

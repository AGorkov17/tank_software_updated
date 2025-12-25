package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Pure game logic: tanks, bullets, obstacles and AI.
 */
public class GameModel {

    private static final float BULLET_SPEED = 650f;

    private final Level level;
    private final Tank playerTank;
    private final List<TankAIController> aiControllers = new ArrayList<>();
    private final List<GameObject> obstacles = new ArrayList<>();
    private final List<Bullet> bullets = new ArrayList<>();
    private final Set<Bullet> bulletsToRemove = new HashSet<>();
    private final List<Command> pendingCommands = new ArrayList<>();
    private final List<GameModelListener> listeners = new ArrayList<>();
    private final CollisionManager collisionManager;

    private TextureRegion bulletTexture;

    public GameModel() {
        this(new CollisionManager());
    }

    public GameModel(CollisionManager collisionManager) {
        this.collisionManager = collisionManager;
        this.level = LevelGenerator.loadLevel();
        this.playerTank = new Tank(Optional.ofNullable(level.getPlayerSpawn()).orElse(new GridPoint2(0, 0)));
        LevelGenerator.placeTanks(level, playerTank);
        createObstacleObjects();
        createAIControllers();
    }

    private void createObstacleObjects() {
        for (GridPoint2 obstacle : level.getObstacles()) {
            GameObject tree = new GameObject(obstacle, 0f);
            obstacles.add(tree);
            notifyObstacleAdded(tree);
        }
    }

    private void createAIControllers() {
        for (Tank tank : level.getTanks()) {
            notifyTankAdded(tank);
            if (tank != playerTank) {
                aiControllers.add(new TankAIController(tank, this));
            }
        }
    }

    public Tank getPlayer() {
        return playerTank;
    }

    public List<Tank> getTanks() {
        return level.getTanks();
    }

    public List<GameObject> getObstacles() {
        return new ArrayList<>(obstacles);
    }

    public void update(float deltaTime) {
        for (Tank tank : level.getTanks()) {
            tank.update(deltaTime);
        }
        updateBullets(deltaTime);
        collisionManager.handleCollisions(level, obstacles, bullets, level.getTanks(), bulletsToRemove, this);
        cleanupRemovedBullets();
    }

    public void collectAiCommands(float deltaTime) {
        for (TankAIController ai : aiControllers) {
            ai.update(deltaTime);
        }
    }

    public void enqueueCommand(Command command) {
        if (command != null) {
            pendingCommands.add(command);
        }
    }

    public void processCommands() {
        if (pendingCommands.isEmpty()) {
            return;
        }
        for (Command command : new ArrayList<>(pendingCommands)) {
            command.execute();
        }
        pendingCommands.clear();
    }

    public void movePlayer(Direction direction) {
        moveTank(playerTank, direction);
    }

    public void moveTank(Tank tank, Direction direction) {
        if (tank == null || !tank.canMove()) {
            return;
        }
        GridPoint2 nextPosition = direction.getNextCoordinates(tank.getCoordinates());
        if (level.isValidPosition(nextPosition) && level.isPositionFree(nextPosition)) {
            tank.move(direction);
        }
    }

    public void shoot(Tank tank) {
        if (tank == null || !tank.canMove() || bulletTexture == null) {
            return;
        }
        Direction direction = tank.getDirection();
        GridPoint2 bulletTile = direction.getNextCoordinates(tank.getCoordinates());
        if (!level.isValidPosition(bulletTile)) {
            return;
        }
        if (level.hasObstacle(bulletTile)) {
            return;
        }
        Tank target = findTankAt(bulletTile, tank);
        if (target != null) {
            collisionManager.applyDamage(target, this);
            return;
        }
        Bullet bullet = createBullet(tank, bulletTile, direction);
        bullets.add(bullet);
        notifyBulletAdded(bullet);
    }

    private Tank findTankAt(GridPoint2 tile, Tank shooter) {
        for (Tank tank : level.getTanks()) {
            if (tank == shooter) {
                continue;
            }
            if (tank.getCoordinates().equals(tile)) {
                return tank;
            }
        }
        return null;
    }

    private Bullet createBullet(Tank owner, GridPoint2 tile, Direction direction) {
        float tileWidth = GameObject.getTileWidth();
        float tileHeight = GameObject.getTileHeight();
        float bulletSize = Math.min(tileWidth, tileHeight) / 4f;

        float centerX = tile.x * tileWidth + tileWidth / 2f;
        float centerY = tile.y * tileHeight + tileHeight / 2f;
        Rectangle bounds = new Rectangle(
                centerX - bulletSize / 2f,
                centerY - bulletSize / 2f,
                bulletSize,
                bulletSize
        );
        Vector2 velocity = new Vector2(direction.getDx(), direction.getDy())
                .nor()
                .scl(BULLET_SPEED);
        return new Bullet(bulletTexture, bounds, velocity, owner);
    }

    private void updateBullets(float deltaTime) {
        for (Bullet bullet : bullets) {
            bullet.update(deltaTime);
        }
    }

    public void setBulletTexture(TextureRegion bulletTexture) {
        this.bulletTexture = bulletTexture;
    }

    public void addListener(GameModelListener listener) {
        listeners.add(listener);
        for (GameObject obstacle : obstacles) {
            listener.onObstacleAdded(obstacle);
        }
        for (Tank tank : level.getTanks()) {
            listener.onTankAdded(tank);
        }
        for (Bullet bullet : bullets) {
            listener.onBulletAdded(bullet);
        }
    }

    void handleTankDeath(Tank tank) {
        level.removeTank(tank);
        notifyTankRemoved(tank);
        tank.resetHealth();
        tank.teleport(LevelGenerator.getRandomFreePosition(level));
        level.addTank(tank);
        notifyTankAdded(tank);
    }

    private void cleanupRemovedBullets() {
        if (bulletsToRemove.isEmpty()) {
            return;
        }
        for (Bullet bullet : new ArrayList<>(bulletsToRemove)) {
            if (bullets.remove(bullet)) {
                notifyBulletRemoved(bullet);
            }
        }
        bulletsToRemove.clear();
    }

    private void notifyTankAdded(Tank tank) {
        for (GameModelListener listener : listeners) {
            listener.onTankAdded(tank);
        }
    }

    private void notifyTankRemoved(Tank tank) {
        for (GameModelListener listener : listeners) {
            listener.onTankRemoved(tank);
        }
    }

    private void notifyObstacleAdded(GameObject obstacle) {
        for (GameModelListener listener : listeners) {
            listener.onObstacleAdded(obstacle);
        }
    }

    private void notifyBulletAdded(Bullet bullet) {
        for (GameModelListener listener : listeners) {
            listener.onBulletAdded(bullet);
        }
    }

    private void notifyBulletRemoved(Bullet bullet) {
        for (GameModelListener listener : listeners) {
            listener.onBulletRemoved(bullet);
        }
    }
}

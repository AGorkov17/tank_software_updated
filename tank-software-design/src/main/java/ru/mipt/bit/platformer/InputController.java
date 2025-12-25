package ru.mipt.bit.platformer;

import com.badlogic.gdx.Input.Keys;

/**
 * Handles player input and translates it into model commands.
 */
public class InputController {

    private final GameModel gameModel;
    private final InputSource inputSource;
    private final ToggleHealthDisplayCommand healthCommand;

    public InputController(GameModel gameModel, InputSource inputSource, UIState uiState) {
        this.gameModel = gameModel;
        this.inputSource = inputSource;
        this.healthCommand = new ToggleHealthDisplayCommand(uiState);
    }

    public void collectCommands() {
        handlePlayerMovement();
        handleShooting();
        handleHealthToggle();
    }

    private void handlePlayerMovement() {
        Tank player = gameModel.getPlayer();
        for (Direction direction : Direction.values()) {
            if (isDirectionPressed(direction)) {
                gameModel.enqueueCommand(new MoveCommand(gameModel, player, direction));
                break;
            }
        }
    }

    private void handleShooting() {
        if (inputSource.isKeyJustPressed(Keys.SPACE)) {
            gameModel.enqueueCommand(new ShootCommand(gameModel, gameModel.getPlayer()));
        }
    }

    private void handleHealthToggle() {
        if (inputSource.isKeyJustPressed(Keys.L)) {
            gameModel.enqueueCommand(healthCommand);
        }
    }

    private boolean isDirectionPressed(Direction direction) {
        switch (direction) {
            case UP:
                return inputSource.isKeyPressed(Keys.UP) || inputSource.isKeyPressed(Keys.W);
            case DOWN:
                return inputSource.isKeyPressed(Keys.DOWN) || inputSource.isKeyPressed(Keys.S);
            case LEFT:
                return inputSource.isKeyPressed(Keys.LEFT) || inputSource.isKeyPressed(Keys.A);
            case RIGHT:
                return inputSource.isKeyPressed(Keys.RIGHT) || inputSource.isKeyPressed(Keys.D);
            default:
                return false;
        }
    }
}

package ru.mipt.bit.platformer;

/**
 * Command that toggles health bar rendering for every tank.
 */
public class ToggleHealthDisplayCommand implements Command {

    private final UIState uiState;

    public ToggleHealthDisplayCommand(UIState uiState) {
        this.uiState = uiState;
    }

    @Override
    public void execute() {
        uiState.toggleHealthDisplay();
    }
}

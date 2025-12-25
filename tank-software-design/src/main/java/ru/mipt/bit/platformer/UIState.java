package ru.mipt.bit.platformer;

/**
 * Stores UI flags that are independent from the gameplay model.
 */
public class UIState {

    private boolean showHealth;

    public boolean isShowHealth() {
        return showHealth;
    }

    public void toggleHealthDisplay() {
        showHealth = !showHealth;
    }
}

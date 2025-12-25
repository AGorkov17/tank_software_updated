package ru.mipt.bit.platformer;

/**
 * Abstraction over keyboard state for input handling.
 */
public interface InputSource {

    boolean isKeyPressed(int key);

    boolean isKeyJustPressed(int key);
}

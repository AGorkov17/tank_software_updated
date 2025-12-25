package ru.mipt.bit.platformer;

import com.badlogic.gdx.Gdx;

/**
 * LibGDX-backed input source.
 */
public class GdxInputSource implements InputSource {

    @Override
    public boolean isKeyPressed(int key) {
        return Gdx.input.isKeyPressed(key);
    }

    @Override
    public boolean isKeyJustPressed(int key) {
        return Gdx.input.isKeyJustPressed(key);
    }
}

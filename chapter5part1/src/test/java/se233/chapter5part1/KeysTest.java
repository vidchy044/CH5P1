package se233.chapter5part1;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se233.chapter5part1.model.Keys;

import static org.junit.jupiter.api.Assertions.*;

public class KeysTest {
    private Keys keys;

    @BeforeAll
    public static void initJfxRuntime(){
        javafx.application.Platform.startup(()-> {});
    }
    @BeforeEach
    public void setUp() {
        keys = new Keys();
    }
    //อันเดว
    @Test
    public void setKeyPressed_givenOneKey_thenKeyIsMarkedAsPressed() {
        keys.setKeyPressed(KeyCode.A); // simulate pressing 'A'
        assertTrue(keys.isPressed(KeyCode.A), "Key A should be marked as pressed");
    }
    //หลายอัน
    @Test
    public void setKeyPressed_givenMultipleKeys_thenAllKeysAreMarkedAsPressed() {
        keys.setKeyPressed(KeyCode.LEFT);
        keys.setKeyPressed(KeyCode.RIGHT);
        keys.setKeyPressed(KeyCode.UP);

        assertTrue(keys.isPressed(KeyCode.LEFT), "Key LEFT should be pressed");
        assertTrue(keys.isPressed(KeyCode.RIGHT), "Key RIGHT should be pressed");
        assertTrue(keys.isPressed(KeyCode.UP), "Key UP should be pressed");
    }
    @Test
    public void setKeyReleased_givenPressedKey_thenKeyIsMarkedAsNotPressed() {
        keys.setKeyPressed(KeyCode.D);
        keys.setKeyReleased(KeyCode.D);
        assertFalse(keys.isPressed(KeyCode.D), "Key D should be marked as not pressed after release");
    }
}

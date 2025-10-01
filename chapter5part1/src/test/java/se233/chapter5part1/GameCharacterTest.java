package se233.chapter5part1;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se233.chapter5part1.model.GameCharacter;
import se233.chapter5part1.view.GameStage;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class GameCharacterTest {
    Field xVelocityField, yVelocityField, yAccelerationField,canJumpField,isJumpingField,isFallingField,yMaxVelocityField;
    private GameCharacter gameCharacter;

    @BeforeAll
    public static void initJfxRuntime(){
        javafx.application.Platform.startup(()-> {});
    }
    @BeforeEach
    public void setup() throws NoSuchFieldException {
        gameCharacter = new GameCharacter(0,30,30,"assets/Character1.png", 4, 3,2, 111,97, KeyCode.A, KeyCode.D, KeyCode.W);
        xVelocityField = gameCharacter.getClass().getDeclaredField("xVelocity");
        yVelocityField = gameCharacter.getClass().getDeclaredField("yVelocity");
        yAccelerationField = gameCharacter.getClass().getDeclaredField("yAcceleration");
        xVelocityField.setAccessible(true);
        yVelocityField.setAccessible(true);
        yAccelerationField.setAccessible(true);
    }
    @Test
    public void  respawn_givenNewGameCharacter_thenCoordinatesAre30_30(){
        gameCharacter.respawn();
        assertEquals(30, gameCharacter.getX(), "Initial x");
        assertEquals(30, gameCharacter.getY(), "Initial y");
    }
    @Test
    public void respawn_givenNewGameCharacter_thenScoreIs0(){
        gameCharacter.respawn();
        assertEquals(0, gameCharacter.getScore(), "Initial score");
    }
    @Test
    public void moveX_givenMoveRightOnce_thenXCoordinateIncreasedByXVelocity() throws IllegalAccessException {
        gameCharacter.respawn();
        gameCharacter.moveRight();
        gameCharacter.moveX();
        assertEquals(30 + xVelocityField.getInt(gameCharacter), gameCharacter.getX(), "Move right x");
    }
    @Test
    public void moveY_givenTwoConsecutiveCalls_thenYVelocityIncreases() throws IllegalAccessException {
        gameCharacter.respawn();
        gameCharacter.moveY();
        int yVelocity1 = yVelocityField.getInt(gameCharacter);
        gameCharacter.moveY();
        int yVelocity2 = yVelocityField.getInt(gameCharacter);
        assertTrue(yVelocity2 > yVelocity1, "Velocity is increasing");
    }
    @Test
    public void moveY_givenTwoConsecutiveCalls_thenYAccelerationUnchanged() throws IllegalAccessException {
        gameCharacter.respawn();
        gameCharacter.moveY();
        int yAcceleration1 = yAccelerationField.getInt(gameCharacter);
        gameCharacter.moveY();
        int yAcceleration2 = yAccelerationField.getInt(gameCharacter);
        assertTrue(yAcceleration1 == yAcceleration2, "Acceleration is not change");
    }
    //check game wall
    @Test
    public void checkReachGameWall_givenXLessThanZero_thenXSetToZero() {
        gameCharacter.respawn();
        gameCharacter.setX(-50);
        gameCharacter.checkReachGameWall();
        assertEquals(0, gameCharacter.getX(), "Character x should be set to 0 when beyond left boundary.");
    }

    @Test
    public void checkReachGameWall_givenXPlusWidthExceedsGameWidth_thenXSetToMaxRight() {
        gameCharacter.respawn();
        int overflowX = GameStage.WIDTH + 50;
        gameCharacter.setX(overflowX);
        gameCharacter.checkReachGameWall();
        int expectedX = GameStage.WIDTH - (int) gameCharacter.getWidth();
        assertEquals(expectedX, gameCharacter.getX(), "Character x should be adjusted to stay within the right boundary.");
    }
    //jump
    @Test
    public void jump_givenCanJumpIsTrue_thenJumpIsInitiated() throws IllegalAccessException, NoSuchFieldException {

        canJumpField = gameCharacter.getClass().getDeclaredField("canJump");
        isJumpingField = gameCharacter.getClass().getDeclaredField("isJumping");
        isFallingField = gameCharacter.getClass().getDeclaredField("isFalling");
        yVelocityField = gameCharacter.getClass().getDeclaredField("yVelocity");
        yMaxVelocityField = gameCharacter.getClass().getDeclaredField("yMaxVelocity");

        canJumpField.setAccessible(true);
        isJumpingField.setAccessible(true);
        isFallingField.setAccessible(true);
        yVelocityField.setAccessible(true);
        yMaxVelocityField.setAccessible(true);

        canJumpField.set(gameCharacter, true);
        int yMaxVelocity = yMaxVelocityField.getInt(gameCharacter);

        gameCharacter.jump();
        assertFalse(canJumpField.getBoolean(gameCharacter), "canJump should be false after jump");
        assertTrue(isJumpingField.getBoolean(gameCharacter), "isJumping should be true after jump");
        assertFalse(isFallingField.getBoolean(gameCharacter), "isFalling should be false after jump");
        assertEquals(yMaxVelocity, yVelocityField.getInt(gameCharacter), "yVelocity should equal yMaxVelocity after jump");
    }
    @Test
    public void jump_whenAirborne_thenJumpIsNotInitiated() throws IllegalAccessException, NoSuchFieldException {
        canJumpField = gameCharacter.getClass().getDeclaredField("canJump");
        isJumpingField = gameCharacter.getClass().getDeclaredField("isJumping");
        isFallingField = gameCharacter.getClass().getDeclaredField("isFalling");
        yVelocityField = gameCharacter.getClass().getDeclaredField("yVelocity");

        canJumpField.setAccessible(true);
        isJumpingField.setAccessible(true);
        isFallingField.setAccessible(true);
        yVelocityField.setAccessible(true);

        canJumpField.set(gameCharacter, false);

        boolean initialJumping = isJumpingField.getBoolean(gameCharacter);
        boolean initialFalling = isFallingField.getBoolean(gameCharacter);
        int initialYVelocity = yVelocityField.getInt(gameCharacter);

        gameCharacter.jump();

        assertFalse(canJumpField.getBoolean(gameCharacter), "canJump should remain false (still airborne)");
        assertEquals(initialJumping, isJumpingField.getBoolean(gameCharacter), "isJumping should not change while airborne");
        assertEquals(initialFalling, isFallingField.getBoolean(gameCharacter), "isFalling should not change while airborne");
        assertEquals(initialYVelocity, yVelocityField.getInt(gameCharacter), "yVelocity should not change while airborne");
    }

    //collide
    @Test
    public void collided_givenHorizontalRightCollision_thenXPositionAdjustedAndMovementStopped() {
        GameCharacter player = new GameCharacter(0, 100, 100, "assets/Character1.png", 4, 3, 2, 111, 97, KeyCode.A, KeyCode.D, KeyCode.W);
        GameCharacter obstacle = new GameCharacter(1, 250, 100, "assets/Character2.png", 4, 4, 1, 129, 66, KeyCode.LEFT, KeyCode.RIGHT, KeyCode.UP);

        player.moveRight();
        player.collided(obstacle);

        int expectedX = Math.min(player.getX(), obstacle.getX() - player.getCharacterWidth());
        assertEquals(expectedX, player.getX(), "Player x should be adjusted after horizontal collision");
        assertFalse(player.isMoveRight, "Movement should stop after horizontal collision");
    }
    private void setPrivateField(Object obj, String fieldName, Object value) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    @Test
    public void collided_givenVerticalCollisionFromAbove_thenScoreIncreasedAndReturnsTrue() {
        GameCharacter fallingPlayer = new GameCharacter(0, 100, 100, "assets/Character1.png", 4, 3, 2, 111, 97, KeyCode.A, KeyCode.D, KeyCode.W);
        GameCharacter target = new GameCharacter(1, 100, 200, "assets/Character2.png", 4, 4, 1, 129, 66, KeyCode.LEFT, KeyCode.RIGHT, KeyCode.UP);

        setPrivateField(fallingPlayer, "isFalling", true);

        int initialScore = fallingPlayer.getScore();
        boolean result = fallingPlayer.collided(target);
        assertTrue(result, "Collision from above should return true");
        assertEquals(initialScore + 1, fallingPlayer.getScore(), "Score should increment after successful vertical collision");
    }
}


package net.augustus.utils;

import net.augustus.events.EventMove;
import net.augustus.utils.interfaces.MC;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;

import static java.lang.Math.*;

public class MovementUtils implements MC {

    public static final double WALK_SPEED = 0.221;
    public static final double BUNNY_SLOPE = 0.66;
    public static final double MOD_SPRINTING = 1.3F;
    public static final double MOD_SNEAK = 0.3F;
    public static final double MOD_ICE = 2.5F;
    public static final double MOD_WEB = 0.105 / WALK_SPEED;
    public static final double JUMP_HEIGHT = 0.42F;
    public static final double BUNNY_FRICTION = 159.9F;
    public static final double Y_ON_GROUND_MIN = 0.00001;
    public static final double Y_ON_GROUND_MAX = 0.0626;

    public static final double AIR_FRICTION = 0.9800000190734863D;
    public static final double WATER_FRICTION = 0.800000011920929D;
    public static final double LAVA_FRICTION = 0.5D;
    public static final double MOD_SWIM = 0.115F / WALK_SPEED;
    public static final double[] MOD_DEPTH_STRIDER = {
            1.0F,
            0.1645F / MOD_SWIM / WALK_SPEED,
            0.1995F / MOD_SWIM / WALK_SPEED,
            1.0F / MOD_SWIM,
    };

    public static final double UNLOADED_CHUNK_MOTION = -0.09800000190735147;
    public static final double HEAD_HITTER_MOTION = -0.0784000015258789;

    public static double jumpMotion() {
        return jumpBoostMotion(JUMP_HEIGHT);
    }

    public static void moveFlying(double increase) {
        if (!MoveUtil.isMoving()) return;
        final double yaw = MoveUtil.direction();
        mc.thePlayer.motionX += -MathHelper.sin((float) yaw) * increase;
        mc.thePlayer.motionZ += MathHelper.cos((float) yaw) * increase;
    }

    public static double jumpBoostMotion(final double motionY) {
        if (!PlayerUtil.nullCheck())
            return 0.42f;

        if (mc.thePlayer.isPotionActive(Potion.jump)) {
            return motionY + (mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F;
        }

        return motionY;
    }


    public static void jump(EventMove event) {
        double jumpY = (double) mc.thePlayer.getJumpUpwardsMotion();

        if(mc.thePlayer.isPotionActive(Potion.jump)) {
            jumpY += (double)((float)(mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
        }

        event.setY(mc.thePlayer.motionY = jumpY);
    }

    public static boolean isOnGround(double height) {
        return !mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, mc.thePlayer.getEntityBoundingBox().offset((double)0.0F, -height, (double)0.0F)).isEmpty();
    }

    public static double getBaseMoveSpeed() {
        double baseSpeed = 0.2873;
        if (mc.thePlayer.isPotionActive(Potion.moveSpeed)) {
            baseSpeed *= (double)1.0F + 0.2 * (double)(mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() + 1);
        }

        return baseSpeed;
    }

    public static boolean isMoving() {
        return mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F;
    }

    public static float getSpeed() {
        return (float) sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX + mc.thePlayer.motionZ * mc.thePlayer.motionZ);
    }

    public static void strafeB(float speed) {
        double yaw = getDirection(mc.thePlayer.rotationYaw);
        mc.thePlayer.motionX = -Math.sin((double)((float)yaw)) * (double)speed;
        mc.thePlayer.motionZ = Math.cos((double)((float)yaw)) * (double)speed;
    }

    public static void strafeB(float speed, float yaw) {
        mc.thePlayer.motionX = -Math.sin((double)yaw) * (double)speed;
        mc.thePlayer.motionZ = Math.cos((double)yaw) * (double)speed;
    }

    public static void strafeB(float speed, float yaw, float moveForward, float moveStrafing) {
        yaw = (float)getDirection(yaw, moveForward, moveStrafing);
        mc.thePlayer.motionX = -Math.sin((double)yaw) * (double)speed;
        mc.thePlayer.motionZ = Math.cos((double)yaw) * (double)speed;
    }

    public static void strafeB() {
        double yaw = getDirection(mc.thePlayer.rotationYaw);
        mc.thePlayer.motionX = -Math.sin((double)((float)yaw)) * getSpeed();
        mc.thePlayer.motionZ = Math.cos((double)((float)yaw)) * getSpeed();
    }

    public static void strafe() {
        strafe(getSpeed());
    }

    public static void strafe(float speed) {
        if (!MoveUtil.isMoving()) return;
        mc.thePlayer.motionX = -sin(getDirection()) * speed;
        mc.thePlayer.motionZ = cos(getDirection()) * speed;
    }

    public static double getDirection() {
        float rotationYaw = mc.thePlayer.rotationYaw;
        if (mc.thePlayer.movementInput.moveForward < 0f) {
            rotationYaw += 180f;
        }
        float forward = 1f;
        if (mc.thePlayer.movementInput.moveForward < 0f) {
            forward = -0.5f;
        } else if (mc.thePlayer.movementInput.moveForward > 0f) {
            forward = 0.5f;
        }
        if (mc.thePlayer.movementInput.moveStrafe > 0f) {
            rotationYaw -= 90f * forward;
        }
        if (mc.thePlayer.movementInput.moveStrafe < 0f) {
            rotationYaw += 90f * forward;
        }
        return Math.toRadians(rotationYaw);
    }

    public static double getDirection(float yaw) {
        float rotationYaw = yaw;
        if (mc.thePlayer.moveForward < 0.0F) {
            rotationYaw = yaw + 180.0F;
        }

        float forward = 1.0F;
        if (mc.thePlayer.moveForward < 0.0F) {
            forward = -0.5F;
        } else if (mc.thePlayer.moveForward > 0.0F) {
            forward = 0.5F;
        }

        if (mc.thePlayer.moveStrafing > 0.0F) {
            rotationYaw -= 90.0F * forward;
        }

        if (mc.thePlayer.moveStrafing < 0.0F) {
            rotationYaw += 90.0F * forward;
        }

        return Math.toRadians((double)rotationYaw);
    }

    public static double getDirectionKeybinds(float yaw) {
        float rotationYaw = yaw;
        if (!Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode()) && Keyboard.isKeyDown(mc.gameSettings.keyBindBack.getKeyCode())) {
            rotationYaw = yaw + 180.0F;
        }

        float forward = 1.0F;
        if (!Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode()) && Keyboard.isKeyDown(mc.gameSettings.keyBindBack.getKeyCode())) {
            forward = -0.5F;
        } else if (Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode()) && !Keyboard.isKeyDown(mc.gameSettings.keyBindBack.getKeyCode())) {
            forward = 0.5F;
        }

        if (Keyboard.isKeyDown(mc.gameSettings.keyBindLeft.getKeyCode()) && !Keyboard.isKeyDown(mc.gameSettings.keyBindRight.getKeyCode())) {
            rotationYaw -= 90.0F * forward;
        }

        if (!Keyboard.isKeyDown(mc.gameSettings.keyBindLeft.getKeyCode()) && Keyboard.isKeyDown(mc.gameSettings.keyBindRight.getKeyCode())) {
            rotationYaw += 90.0F * forward;
        }

        return Math.toRadians((double)rotationYaw);
    }

    public static double getDirection(float yaw, float moveForward, float moveStrafing) {
        float rotationYaw = yaw;
        if (moveForward < 0.0F) {
            rotationYaw = yaw + 180.0F;
        }

        float forward = 1.0F;
        if (moveForward < 0.0F) {
            forward = -0.5F;
        } else if (moveForward > 0.0F) {
            forward = 0.5F;
        }

        if (moveStrafing > 0.0F) {
            rotationYaw -= 90.0F * forward;
        }

        if (moveStrafing < 0.0F) {
            rotationYaw += 90.0F * forward;
        }

        return Math.toRadians((double)rotationYaw);
    }

    public static void stop() {
        mc.thePlayer.motionX = 0;
        mc.thePlayer.motionZ = 0;
    }

    public static void resetMotion(boolean y) {
        mc.thePlayer.motionX = 0.0;
        mc.thePlayer.motionZ = 0.0;
        if (y) {
            mc.thePlayer.motionY = 0.0;
        }
    }

    public static boolean jumpDown() {
        return false;
    }
}


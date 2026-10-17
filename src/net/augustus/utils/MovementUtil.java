package net.augustus.utils;

import net.augustus.events.EventMove;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import org.lwjgl.util.vector.Vector2f;

import static net.augustus.utils.interfaces.MC.mc;

public class MovementUtil {

    public static final double WALK_SPEED = 0.221;
    public static final double BUNNY_SLOPE = 0.66;
    public static final double MOD_SPRINTING = 1.2999999523162842;
    public static final double MOD_SNEAK = 0.30000001192092896;
    public static final double MOD_ICE = 2.5;
    public static final double MOD_WEB = 0.4751131221719457;
    public static final double JUMP_HEIGHT = 0.41999998688697815;
    public static final double BUNNY_FRICTION = 159.89999389648438;
    public static final double Y_ON_GROUND_MIN = 1.0E-5;
    public static final double Y_ON_GROUND_MAX = 0.0626;
    public static final double AIR_FRICTION = 0.9800000190734863;
    public static final double WATER_FRICTION = 0.800000011920929;
    public static final double LAVA_FRICTION = 0.5;
    public static final double MOD_SWIM = 0.5203620003898759;
    public static final double[] MOD_DEPTH_STRIDER = new double[]{1.0, 1.4304347400741908, 1.7347825295420372, 1.9217390955733897};

    public void MovementUtils() {
    }

    public static int getSpeedEffect() {
        return mc.thePlayer.isPotionActive(Potion.moveSpeed) ? mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() + 1 : 0;
    }

    public static void stop() {
        mc.thePlayer.motionX = 0.0;
        mc.thePlayer.motionZ = 0.0;
    }

    public static boolean isMoving() {
        if (mc.thePlayer == null) {
            return false;
        } else {
            return mc.thePlayer.movementInput.moveForward != 0.0F || mc.thePlayer.movementInput.moveStrafe != 0.0F;
        }
    }

    public static boolean enoughMovementForSprinting() {
        return Math.abs(mc.thePlayer.moveForward) >= 0.8F || Math.abs(mc.thePlayer.moveStrafing) >= 0.8F;
    }

    public static double speed() {
        return Math.hypot(mc.thePlayer.motionX, mc.thePlayer.motionZ);
    }

    public static boolean canSprint(boolean legit) {
        return legit ? mc.thePlayer.moveForward >= 0.8F && !mc.thePlayer.isCollidedHorizontally && (mc.thePlayer.getFoodStats().getFoodLevel() > 6 || mc.thePlayer.capabilities.allowFlying) && !mc.thePlayer.isPotionActive(Potion.blindness) && !mc.thePlayer.isUsingItem() && !mc.thePlayer.isSneaking() : enoughMovementForSprinting();
    }

    public static double getAllowedHorizontalDistance() {
        return getAllowedHorizontalDistance(true);
    }

    public static int depthStriderLevel() {
        return EnchantmentHelper.getDepthStriderModifier(mc.thePlayer);
    }

    public static double predictedMotion(double motion, int ticks) {
        if (ticks == 0) {
            return motion;
        } else {
            double predicted = motion;

            for(int i = 0; i < ticks; ++i) {
                predicted = (predicted - 0.08) * 0.9800000190734863;
            }

            return predicted;
        }
    }

    public static double getAllowedHorizontalDistance(boolean allowSprint) {
        boolean useBaseModifiers = false;
        double horizontalDistance;
        if (mc.thePlayer.isInWeb()) {
            horizontalDistance = 0.105;
        } else if (!mc.thePlayer.isInWater() && !mc.thePlayer.isInLava()) {
            if (mc.thePlayer.isSneaking()) {
                horizontalDistance = 0.0663000026345253;
            } else {
                horizontalDistance = 0.221;
                useBaseModifiers = true;
            }
        } else {
            horizontalDistance = 0.11500000208616258;
            int depthStriderLevel = depthStriderLevel();
            if (depthStriderLevel > 0) {
                horizontalDistance *= MOD_DEPTH_STRIDER[depthStriderLevel];
                useBaseModifiers = true;
            }
        }

        if (useBaseModifiers) {
            if (canSprint(false) && allowSprint) {
                horizontalDistance *= 1.2999999523162842;
            }

            if (mc.thePlayer.isPotionActive(Potion.moveSpeed) && mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() > 0) {
                horizontalDistance *= 1.0 + 0.2 * (double)(mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() + 1);
            }

            if (mc.thePlayer.isPotionActive(Potion.moveSlowdown)) {
                horizontalDistance = 0.29;
            }
        }

        return horizontalDistance;
    }

    public static void resetMotion(Boolean y) {
        mc.thePlayer.motionX = 0.0;
        mc.thePlayer.motionZ = 0.0;
        if (y) {
            mc.thePlayer.motionY = 0.0;
        }

    }

    public static boolean jumpDown() {
        return mc.gameSettings.keyBindJump.isKeyDown();
    }

    public static void move(float speed) {
        if (isMoving()) {
            float rotationYaw = mc.thePlayer.rotationYaw;
            if (mc.thePlayer.movementInput.moveForward < 0.0F) {
                rotationYaw += 180.0F;
            }

            float forward = 1.0F;
            if (mc.thePlayer.movementInput.moveForward < 0.0F) {
                forward = -0.5F;
            } else if (mc.thePlayer.movementInput.moveForward > 0.0F) {
                forward = 0.5F;
            }

            if (mc.thePlayer.movementInput.moveStrafe > 0.0F) {
                rotationYaw -= 90.0F * forward;
            }

            if (mc.thePlayer.movementInput.moveStrafe < 0.0F) {
                rotationYaw += 90.0F * forward;
            }

            double yaw = (double)((float)Math.toRadians((double)rotationYaw));
            EntityPlayerSP var10000 = mc.thePlayer;
            var10000.motionX += -Math.sin(yaw) * (double)speed;
            var10000 = mc.thePlayer;
            var10000.motionZ += Math.cos(yaw) * (double)speed;
        }
    }

    public static void strafe2() {
        strafe2(speed());
    }

    public static double direction() {
        float rotationYaw = 0;


        if (mc.thePlayer.moveForward < 0.0F) {
            rotationYaw += 180.0F;
        }

        float forward = 1.0F;
        if (mc.thePlayer.moveForward < 0.0F) {
            forward = -0.5F;
        } else if (mc.thePlayer.moveForward > 0.0F) {
            forward = 0.5F;
        }

        if (mc.thePlayer.moveStrafing > 0.0F) {
            rotationYaw -= 70.0F * forward;
        }

        if (mc.thePlayer.moveStrafing < 0.0F) {
            rotationYaw += 70.0F * forward;
        }

        return Math.toRadians((double)rotationYaw);
    }

    public static void strafe2(double speed) {
        double yaw = direction();
        mc.thePlayer.motionX = (double)(-MathHelper.sin((float)yaw)) * speed;
        mc.thePlayer.motionZ = (double)MathHelper.cos((float)yaw) * speed;
    }

    public static void strafe2(double speed, float yaw) {
        yaw = (float)Math.toRadians((double)yaw);
        mc.thePlayer.motionX = (double)(-MathHelper.sin(yaw)) * speed;
        mc.thePlayer.motionZ = (double)MathHelper.cos(yaw) * speed;
    }

    public static float strafe(float speed) {
        if (!isMoving()) {
            return -1.0F;
        } else {
            float rotationYaw = 0;


            if (mc.thePlayer.movementInput.moveForward < 0.0F) {
                rotationYaw += 180.0F;
            }

            float forward = 1.0F;
            if (mc.thePlayer.movementInput.moveForward < 0.0F) {
                forward = -0.5F;
            } else if (mc.thePlayer.movementInput.moveForward > 0.0F) {
                forward = 0.5F;
            }

            if (mc.thePlayer.movementInput.moveStrafe > 0.0F) {
                rotationYaw -= 90.0F * forward;
            }

            if (mc.thePlayer.movementInput.moveStrafe < 0.0F) {
                rotationYaw += 90.0F * forward;
            }

            mc.thePlayer.motionX = (double)(-MathHelper.sin((float)Math.toRadians((double)rotationYaw)) * speed);
            mc.thePlayer.motionZ = (double)(MathHelper.cos((float)Math.toRadians((double)rotationYaw)) * speed);
            return 0.0F;
        }
    }

    public static float getMoveYaw(float yaw) {
        Vector2f from = new Vector2f((float)mc.thePlayer.lastTickPosX, (float)mc.thePlayer.lastTickPosZ);
        Vector2f to = new Vector2f((float)mc.thePlayer.posX, (float)mc.thePlayer.posZ);
        Vector2f diff = new Vector2f(to.x - from.x, to.y - from.y);
        double x = (double)diff.x;
        double z = (double)diff.y;
        if (x != 0.0 && z != 0.0) {
            yaw = (float)Math.toDegrees((Math.atan2(-x, z) + (double)MathHelper.PI2) % (double)MathHelper.PI2);
        }

        return yaw;
    }

    public static void setSpeed(double moveSpeed, float yaw, double strafe, double forward) {
        if (forward != 0.0) {
            if (strafe > 0.0) {
                yaw += (float)(forward > 0.0 ? -45 : 45);
            } else if (strafe < 0.0) {
                yaw += (float)(forward > 0.0 ? 45 : -45);
            }

            strafe = 0.0;
            if (forward > 0.0) {
                forward = 1.0;
            } else if (forward < 0.0) {
                forward = -1.0;
            }
        }

        if (strafe > 0.0) {
            strafe = 1.0;
        } else if (strafe < 0.0) {
            strafe = -1.0;
        }

        double mx = Math.cos(Math.toRadians((double)(yaw + 90.0F)));
        double mz = Math.sin(Math.toRadians((double)(yaw + 90.0F)));
        mc.thePlayer.motionX = forward * moveSpeed * mx + strafe * moveSpeed * mz;
        mc.thePlayer.motionZ = forward * moveSpeed * mz - strafe * moveSpeed * mx;
    }



    public static void setSpeed(double moveSpeed) {
        setSpeed(moveSpeed, mc.thePlayer.rotationYaw, (double)mc.thePlayer.movementInput.moveStrafe, (double)mc.thePlayer.movementInput.moveForward);
    }

    public static void setSpeed(EventMove moveEvent, double moveSpeed, float yaw, double strafe, double forward) {
        if (forward != 0.0) {
            if (strafe > 0.0) {
                yaw += (float)(forward > 0.0 ? -45 : 45);
            } else if (strafe < 0.0) {
                yaw += (float)(forward > 0.0 ? 45 : -45);
            }

            strafe = 0.0;
            if (forward > 0.0) {
                forward = 1.0;
            } else if (forward < 0.0) {
                forward = -1.0;
            }
        }

        if (strafe > 0.0) {
            strafe = 1.0;
        } else if (strafe < 0.0) {
            strafe = -1.0;
        }

        double mx = Math.cos(Math.toRadians((double)(yaw + 90.0F)));
        double mz = Math.sin(Math.toRadians((double)(yaw + 90.0F)));
        moveEvent.setX(forward * moveSpeed * mx + strafe * moveSpeed * mz);
        moveEvent.setZ(forward * moveSpeed * mz - strafe * moveSpeed * mx);
    }

    public static void setSpeed(EventMove moveEvent, double moveSpeed) {
        setSpeed(moveEvent, moveSpeed, mc.thePlayer.rotationYaw, (double)mc.thePlayer.movementInput.moveStrafe, (double)mc.thePlayer.movementInput.moveForward);
    }

    public static double getBaseMoveSpeed() {
        double baseSpeed = (double)mc.thePlayer.capabilities.getWalkSpeed() * 2.873;
        if (mc.thePlayer.isPotionActive(Potion.moveSlowdown)) {
            baseSpeed /= 1.0 + 0.2 * (double)(mc.thePlayer.getActivePotionEffect(Potion.moveSlowdown).getAmplifier() + 1);
        }

        if (mc.thePlayer.isPotionActive(Potion.moveSpeed)) {
            baseSpeed *= 1.0 + 0.2 * (double)(mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() + 1);
        }

        return baseSpeed;
    }

    public static void sendFlyingCapabilities(boolean isFlying, boolean allowFlying) {
        PlayerCapabilities playerCapabilities = new PlayerCapabilities();
        playerCapabilities.isFlying = isFlying;
        playerCapabilities.allowFlying = allowFlying;
        PacketUtils.sendPacketNoEvent(new C13PacketPlayerAbilities(playerCapabilities));
    }

    public static double getBaseMoveSpeed2() {
        double baseSpeed = (double)mc.thePlayer.capabilities.getWalkSpeed() * (mc.thePlayer.isSprinting() ? 2.873 : 2.215);
        if (mc.thePlayer.isPotionActive(Potion.moveSlowdown)) {
            baseSpeed /= 1.0 + 0.2 * (double)(mc.thePlayer.getActivePotionEffect(Potion.moveSlowdown).getAmplifier() + 1);
        }

        if (mc.thePlayer.isPotionActive(Potion.moveSpeed)) {
            baseSpeed *= 1.0 + 0.2 * (double)(mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() + 1);
        }

        return baseSpeed;
    }

    public static double getBaseMoveSpeedStupid() {
        double sped = 0.2873;
        if (mc.thePlayer.isPotionActive(Potion.moveSpeed)) {
            sped *= 1.0 + 0.2 * (double)(mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() + 1);
        }

        return sped;
    }

    public static boolean isOnGround(double height) {
        return !mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, mc.thePlayer.getEntityBoundingBox().offset(0.0, -height, 0.0)).isEmpty();
    }

    public static float getSpeed() {
        return mc.thePlayer != null && mc.theWorld != null ? (float)Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX + mc.thePlayer.motionZ * mc.thePlayer.motionZ) : 0.0F;
    }

    public static float getMaxFallDist() {
        return (float)(mc.thePlayer.getMaxFallHeight() + (mc.thePlayer.isPotionActive(Potion.jump) ? mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1 : 0));
    }
}


package net.augustus.utils.skid.gothaj;

import net.augustus.modules.misc.MidClick;
import net.augustus.utils.RotationUtil;
import net.augustus.utils.interfaces.MM;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class EntityUtils {
    public static Minecraft mc = Minecraft.getMinecraft();
    public static int size = 0;
    public static Timer timer = new Timer();

    public EntityUtils() {
    }

    public static EntityLivingBase getTarget(double range, String targetMode, String attackMode, int switchTimer, boolean teams, boolean troughWalls, boolean dead, boolean invisible) {
        EntityLivingBase target = null;
        Stream var10000 = mc.theWorld.loadedEntityList.stream();
        EntityLivingBase.class.getClass();
        List<Entity> targets = (List)var10000.filter(EntityLivingBase.class::isInstance).collect(Collectors.toList());
        targets = (List)targets.stream().filter((entity) -> {
            return (double)mc.thePlayer.getDistanceToEntity(entity) < range && entity != mc.thePlayer && !(entity instanceof EntityArmorStand);
        }).collect(Collectors.toList());
        targets.removeIf((entity) -> {
            return !invisible && entity.isInvisible();
        });
        targets.removeIf((entity) -> {
            return !dead && (((EntityLivingBase)entity).getHealth() <= 0.0F || entity.isDead);
        });
        if (MidClick.friends != null && MM.mm.midClick.isToggled() && !MM.mm.midClick.noFiends) {
            Iterator var11 = MidClick.friends.iterator();

            while(var11.hasNext()) {
                String friend = (String)var11.next();
                targets.removeIf((entity) -> {
                    return entity.getName().equalsIgnoreCase(friend);
                });
            }
        }

        targets.removeIf((entity) -> {
            return teams && MM.mm.teams.isInYourTeam(entity);
        });

        try {
            targets.removeIf((entity) -> {
                return teams && entity instanceof EntityPlayer && MM.mm.teams.isInYourTeam(entity);
            });
        } catch (Exception var13) {
            var13.printStackTrace();
        }

        targets.removeIf((entity) -> {
            return !troughWalls && !mc.thePlayer.canEntityBeSeen(entity);
        });
        targets.sort(Comparator.comparingDouble((entity) -> {
            return (double)mc.thePlayer.getDistanceToEntity(entity);
        }));
        switch (targetMode.toLowerCase()) {
            case "players":
                var10000 = targets.stream();
                EntityPlayer.class.getClass();
                targets = (List)var10000.filter(EntityPlayer.class::isInstance).collect(Collectors.toList());
            default:
                if (!targets.isEmpty()) {
                    switch (attackMode.toLowerCase()) {
                        case "single":
                            target = (EntityLivingBase)targets.get(0);
                            break;
                        case "switch":
                            if (timer.hasTimeElapsed((double)switchTimer, true)) {
                                ++size;
                            }

                            if (targets.size() > 0 && size >= targets.size()) {
                                size = 0;
                            }

                            target = (EntityLivingBase)targets.get(size);
                    }
                }

                return target;
        }
    }

    public static EntityLivingBase getTargetBox(double range, String targetMode, String attackMode, int switchTimer, boolean teams, boolean troughWalls, boolean dead, boolean invisible) {
        EntityLivingBase target = null;
        Stream var10000 = mc.theWorld.loadedEntityList.stream();
        EntityLivingBase.class.getClass();
        List<Entity> targets = (List)var10000.filter(EntityLivingBase.class::isInstance).collect(Collectors.toList());
        targets = (List)targets.stream().filter((entity) -> {
            return getDistanceToEntityBox(entity) < range && entity != mc.thePlayer && !(entity instanceof EntityArmorStand);
        }).collect(Collectors.toList());
        targets.removeIf((entity) -> {
            return !invisible && entity.isInvisible();
        });
        targets.removeIf((entity) -> {
            return !dead && (((EntityLivingBase)entity).getHealth() <= 0.0F || entity.isDead);
        });
        if (MidClick.friends != null && MM.mm.midClick.isToggled() && !MM.mm.midClick.noFiends) {
            Iterator var11 = MidClick.friends.iterator();

            while(var11.hasNext()) {
                String friend = (String)var11.next();
                targets.removeIf((entity) -> {
                    return entity.getName().equalsIgnoreCase(friend);
                });
            }
        }

        targets.removeIf((entity) -> {
            return teams && mc.thePlayer.isOnSameTeam((EntityLivingBase)entity);
        });

        try {
            targets.removeIf((entity) -> {
                return teams && entity instanceof EntityPlayer && isInSameTeam((EntityPlayer)entity);
            });
        } catch (Exception var13) {
        }

        targets.removeIf((entity) -> {
            return !troughWalls && !mc.thePlayer.canEntityBeSeen(entity);
        });
        targets.sort(Comparator.comparingDouble((entity) -> {
            return (double)mc.thePlayer.getDistanceToEntity(entity);
        }));
        switch (targetMode.toLowerCase()) {
            case "players":
                var10000 = targets.stream();
                EntityPlayer.class.getClass();
                targets = (List)var10000.filter(EntityPlayer.class::isInstance).collect(Collectors.toList());
            default:
                if (!targets.isEmpty()) {
                    switch (attackMode.toLowerCase()) {
                        case "single":
                            target = (EntityLivingBase)targets.get(0);
                            break;
                        case "switch":
                            if (timer.hasTimeElapsed((double)switchTimer, true)) {
                                ++size;
                            }

                            if (targets.size() > 0 && size >= targets.size()) {
                                size = 0;
                            }

                            target = (EntityLivingBase)targets.get(size);
                    }
                }

                return target;
        }
    }

    public static boolean isInSameTeam(EntityPlayer player) {
        try {
            String[] name = mc.thePlayer.getDisplayName().getUnformattedText().split("");
            String[] parts = player.getDisplayName().getUnformattedText().split("");
            boolean b = Arrays.asList(name).contains("�") && Arrays.asList(parts).contains("�") && ((String)Arrays.asList(name).get(Arrays.asList(name).indexOf("�") + 1)).equals(Arrays.asList(parts).get(Arrays.asList(parts).indexOf("�") + 1));
            return b;
        } catch (Exception var4) {
            return false;
        }
    }

    public static double getDistanceToEntityBox(Entity entity) {
        Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
        Vec3 pos = RotationUtil.getBestHitVec(entity);
        double xDist = Math.abs(pos.xCoord - eyes.xCoord);
        double yDist = Math.abs(pos.yCoord - eyes.yCoord);
        double zDist = Math.abs(pos.zCoord - eyes.zCoord);
        return Math.sqrt(Math.pow(xDist, 2.0) + Math.pow(yDist, 2.0) + Math.pow(zDist, 2.0));
    }

    public static double getDistanceToPositionBox(Entity entity, double posX, double posY, double posZ) {
        Vec3 positionEyes = mc.thePlayer.getPositionEyes(1.0F);
        float f11 = entity.getCollisionBorderSize();
        AxisAlignedBB entityBoundingBox = entity.getEntityBoundingBox().expand((double)f11, (double)f11, (double)f11).offset(posX - entity.posX, posY - entity.posY, posZ - entity.posZ);
        double ex = MathHelper.clamp_double(positionEyes.xCoord, entityBoundingBox.minX, entityBoundingBox.maxX);
        double ey = MathHelper.clamp_double(positionEyes.yCoord, entityBoundingBox.minY, entityBoundingBox.maxY);
        double ez = MathHelper.clamp_double(positionEyes.zCoord, entityBoundingBox.minZ, entityBoundingBox.maxZ);
        Vec3 pos = new Vec3(ex, ey - 0.4, ez);
        double xDist = Math.abs(pos.xCoord - positionEyes.xCoord);
        double yDist = Math.abs(pos.yCoord - positionEyes.yCoord);
        double zDist = Math.abs(pos.zCoord - positionEyes.zCoord);
        return Math.sqrt(Math.pow(xDist, 2.0) + Math.pow(yDist, 2.0) + Math.pow(zDist, 2.0));
    }
}


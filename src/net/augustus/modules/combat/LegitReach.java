package net.augustus.modules.combat;

import net.augustus.events.*;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.misc.MidClick;
import net.augustus.settings.*;
import net.augustus.utils.LogUtil;
import net.augustus.utils.PrePostUtil;
import net.augustus.utils.RenderUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.skid.atani.EntitiesUtil;
import net.augustus.utils.skid.atani.FightUtil;
import net.augustus.utils.skid.atani.VecUtil;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.OldServerPinger;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.ThreadQuickExitException;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.play.client.*;
import net.minecraft.network.play.server.*;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.LinkedBlockingQueue;

public class LegitReach extends Module {
    public boolean oldPacket_BlockPackets;
    public LinkedBlockingQueue<Packet<?>> postFix_StoredPackets = new LinkedBlockingQueue();
    public final StringValue mode = new StringValue(298, "Mode", this, "Packet", new String[]{"Packet", "OldPacket"});
    public BooleanValue oldPacket_PacketVelocity = new BooleanValue(11835, "Velocity", this, true);
    public BooleanValue oldPacket_PacketVelocityExplosion = new BooleanValue(9272, "ExplosionVelocity", this, true);
    public BooleanValue oldPacket_PacketTimeUpdate = new BooleanValue(2644, "TimeUpdate", this, true);
    public BooleanValue oldPacket_PacketKeepAlive = new BooleanValue(13599, "KeepAlive", this, true);
    public BooleanValue oldPacket_PacketS32 = new BooleanValue(13878, "S32", this, false);
    public BooleanValue attack_Players = new BooleanValue(1265, "Players", this, true);
    public BooleanValue attack_Animals = new BooleanValue(127, "Animals", this, true);
    public BooleanValue attack_Monsters = new BooleanValue(14517, "Monsters", this, true);
    public BooleanValue attack_Invisibles = new BooleanValue(3961, "Invisibles", this, true);
    public BooleansSetting oldPacket_packetsToDelay;
    public BooleansSetting attack_Setting_Targets;
    public DoubleValue oldPacket_Delay;
    public DoubleValue oldPacket_MaximumRange;
    public final DoubleValue packet_MinRange;
    public final DoubleValue packet_MaxStartRange;
    public final DoubleValue packet_MaxActiveRange;
    public final DoubleValue packet_MinDelay;
    public final DoubleValue packet_MaxDelay;
    public final DoubleValue packetLimit_Amount;
    public BooleanValue oldPacket_OnlyWhenNeeded;
    public final DoubleValue packet_MaxHurtTime;
    public final DoubleValue packet_MinReleaseRange;
    public final BooleanValue limitPacketAmount;
    public final BooleanValue packet_SyncHurtTime;
    public final BooleanValue attack_OnlyKillAura;
    public final BooleanValue packet_ResetOnVelocity;
    public final BooleanValue packet_ResetOnLagging;
    public BooleanValue cancelPost;
    public BooleanValue CancelPost_C07;
    public BooleanValue CancelPost_C08;
    public BooleanValue cancelPost_Debug;
    public BooleanValue storePost;
    public BooleanValue storePost_C0A;
    public BooleanValue storePost_C02;
    public BooleanValue storePost_C0E;
    public BooleanValue storePost_Debug;
    public final BooleanValue renderEntity;
    public BooleanValue suffix;
    public final ArrayList<Packet<INetHandler>> packets;
    public EntityLivingBase entity;
    public INetHandler packetListener;
    public WorldClient lastWorld;
    public final TimeHelper timeHelper;
    public final ArrayList<Packet<INetHandler>> storedPackets;
    public final ArrayList<Entity> targets;
    public KillAura killAura;
    public TimeHelper freezeTimer;
    public Entity targetEntity;
    public boolean freezingNeeded;
    private boolean restarted;

    public LegitReach() {
        super("LegitReach", new Color(110, 186, 9), Categorys.COMBAT);
        this.oldPacket_packetsToDelay = new BooleansSetting(12249, "PacketsToDelay", this, new Setting[]{this.oldPacket_PacketVelocity, this.oldPacket_PacketVelocityExplosion, this.oldPacket_PacketTimeUpdate, this.oldPacket_PacketKeepAlive, this.oldPacket_PacketS32});
        this.attack_Setting_Targets = new BooleansSetting(10002, "Targets", this, new Setting[]{this.attack_Players, this.attack_Monsters, this.attack_Animals, this.attack_Invisibles});
        this.oldPacket_Delay = new DoubleValue(16269, "Delay", this, 450.0, 0.0, 5000.0, 0);
        this.oldPacket_MaximumRange = new DoubleValue(6005, "MaxRange", this, 6.0, 1.0, 6.0, 3);
        this.packet_MinRange = new DoubleValue(4988, "MinRange", this, 2.9000000953674316, 0.0, 6.0, 3);
        this.packet_MaxStartRange = new DoubleValue(2961, "MaxStartRange", this, 3.200000047683716, 2.0, 4.0, 3);
        this.packet_MaxActiveRange = new DoubleValue(12772, "MaxActiveRange", this, 5.0, 2.0, 6.0, 3);
        this.packet_MinDelay = new DoubleValue(3435, "MinDelay", this, 100.0, 0.0, 500.0, 0);
        this.packet_MaxDelay = new DoubleValue(10936, "MaxDelay", this, 200.0, 0.0, 1000.0, 1);
        this.packetLimit_Amount = new DoubleValue(109236, "PacketLimitation", this, 20.0, 0.0, 64.0, 0);
        this.oldPacket_OnlyWhenNeeded = new BooleanValue(6287, "OnlyWhenNeeded", this, true);
        this.packet_MaxHurtTime = new DoubleValue(1959, "MaxHurtTime", this, 6.0, 0.0, 10.0, 0);
        this.packet_MinReleaseRange = new DoubleValue(15324, "MinReleaseRange", this, 3.200000047683716, 2.0, 6.0, 3);
        this.limitPacketAmount = new BooleanValue(4373, "LimitPacketAmount", this, true);
        this.packet_SyncHurtTime = new BooleanValue(473, "SyncHTPing", this, true);
        this.attack_OnlyKillAura = new BooleanValue(5503, "OnlyKillAura", this, true);
        this.packet_ResetOnVelocity = new BooleanValue(3705, "ReleaseOnVelocity", this, true);
        this.packet_ResetOnLagging = new BooleanValue(12729, "ReleaseOnFlag", this, true);
        this.cancelPost = new BooleanValue(4080, "CancelPost", this, true);
        this.CancelPost_C07 = new BooleanValue(14604, "CancelC07", this, true);
        this.CancelPost_C08 = new BooleanValue(12842, "CancelC08", this, true);
        this.cancelPost_Debug = new BooleanValue(14437, "CancelPostDebug", this, true);
        this.storePost = new BooleanValue(15119, "StorePost", this, true);
        this.storePost_C0A = new BooleanValue(10769, "StoreC0A", this, true);
        this.storePost_C02 = new BooleanValue(1415, "StoreC02", this, true);
        this.storePost_C0E = new BooleanValue(11522, "StoreC0E", this, true);
        this.storePost_Debug = new BooleanValue(11593, "StorePostDebug", this, true);
        this.renderEntity = new BooleanValue(12165, "RenderEntity", this, true);
        this.suffix = new BooleanValue(14891, "Suffix", this, false);
        this.packets = new ArrayList();
        this.entity = null;
        this.packetListener = null;
        this.timeHelper = new TimeHelper();
        this.storedPackets = new ArrayList();
        this.targets = new ArrayList();
        this.freezeTimer = new TimeHelper();
        this.targetEntity = null;
        this.freezingNeeded = false;
        this.restarted = false;
    }

    @EventTarget
    public void onEventMove(EventMove eventMove) {
        if (this.mode.getSelected().equals("OldPacket")) {
            this.setSuffix(this.packets.size() + " " + this.mode.getSelected() + " " + this.oldPacket_Delay.getValue() + "ms", this.suffix.getBoolean());
        } else {
            this.setSuffix(this.storedPackets.size() + " " + this.mode.getSelected() + " " + this.packet_MinDelay.getValue() + "-" + this.packet_MaxDelay.getValue() + "ms", this.suffix.getBoolean());
        }

    }

    @EventTarget
    public void onEventEarlyTick(EventEarlyTick eventEarlyTick) {
        if (this.mode.getSelected().equalsIgnoreCase("OldPacket")) {
            try {
                if (mc.thePlayer != null && this.packetListener != null && mc.theWorld != null && this.oldPacket_CanAttacked(this.entity)) {
                    double d0 = (double)this.entity.realPosX / 32.0;
                    double d1 = (double)this.entity.realPosY / 32.0;
                    double d2 = (double)this.entity.realPosZ / 32.0;
                    double d3 = (double)this.entity.serverPosX / 32.0;
                    double d4 = (double)this.entity.serverPosY / 32.0;
                    double d5 = (double)this.entity.serverPosZ / 32.0;
                    AxisAlignedBB alignedBB = new AxisAlignedBB(d3 - (double)this.entity.width, d4, d5 - (double)this.entity.width, d3 + (double)this.entity.width, d4 + (double)this.entity.height, d5 + (double)this.entity.width);
                    Vec3 positionEyes = mc.thePlayer.getPositionEyes(mc.getTimer().renderPartialTicks);
                    double currentX = MathHelper.clamp_double(positionEyes.xCoord, alignedBB.minX, alignedBB.maxX);
                    double currentY = MathHelper.clamp_double(positionEyes.yCoord, alignedBB.minY, alignedBB.maxY);
                    double currentZ = MathHelper.clamp_double(positionEyes.zCoord, alignedBB.minZ, alignedBB.maxZ);
                    AxisAlignedBB alignedBB2 = new AxisAlignedBB(d0 - (double)this.entity.width, d1, d2 - (double)this.entity.width, d0 + (double)this.entity.width, d1 + (double)this.entity.height, d2 + (double)this.entity.width);
                    double realX = MathHelper.clamp_double(positionEyes.xCoord, alignedBB2.minX, alignedBB2.maxX);
                    double realY = MathHelper.clamp_double(positionEyes.yCoord, alignedBB2.minY, alignedBB2.maxY);
                    double realZ = MathHelper.clamp_double(positionEyes.zCoord, alignedBB2.minZ, alignedBB2.maxZ);
                    double distance = this.oldPacket_MaximumRange.getValue();
                    if (!mc.thePlayer.canEntityBeSeen(this.entity)) {
                        distance = distance > 3.0 ? 3.0 : distance;
                    }

                    double bestX = MathHelper.clamp_double(positionEyes.xCoord, this.entity.getEntityBoundingBox().minX, this.entity.getEntityBoundingBox().maxX);
                    double bestY = MathHelper.clamp_double(positionEyes.yCoord, this.entity.getEntityBoundingBox().minY, this.entity.getEntityBoundingBox().maxY);
                    double bestZ = MathHelper.clamp_double(positionEyes.zCoord, this.entity.getEntityBoundingBox().minZ, this.entity.getEntityBoundingBox().maxZ);
                    boolean b = positionEyes.distanceTo(new Vec3(bestX, bestY, bestZ)) > 2.9 || mc.thePlayer.hurtTime < 8 && mc.thePlayer.hurtTime > 1;
                    if (!this.oldPacket_OnlyWhenNeeded.getBoolean()) {
                        b = true;
                        this.oldPacket_BlockPackets = true;
                    }

                    if (!b || !(positionEyes.distanceTo(new Vec3(realX, realY, realZ)) > positionEyes.distanceTo(new Vec3(currentX, currentY, currentZ)) + 0.05) || !(mc.thePlayer.getDistance(d0, d1, d2) < distance) || this.timeHelper.reached((long)this.oldPacket_Delay.getValue())) {
                        this.oldPacket_BlockPackets = false;
                        this.resetPackets(this.packetListener);
                        this.timeHelper.reset();
                    }
                }
            } catch (Exception var38) {
                Exception e = var38;
                e.printStackTrace();
            }
        }

    }

    @EventTarget
    public void onEventSendPacket(EventSendPacket eventSendPacket) {
        Packet p = eventSendPacket.getPacket();
        if (this.cancelPost.getBoolean() && this.cancelPost.isVisible() && PrePostUtil.isPost() && !this.packets.isEmpty() && (p instanceof C07PacketPlayerDigging && this.CancelPost_C07.getBoolean() || p instanceof C08PacketPlayerBlockPlacement && this.CancelPost_C08.getBoolean())) {
            if (this.cancelPost_Debug.getBoolean()) {
                LogUtil.addChatMessage("Cancelled Post �2" + p + "�F Packet!");
            }

            eventSendPacket.setCanceled(true);
        }

        if (this.storePost.getBoolean() && this.storePost.isVisible() && PrePostUtil.isPost() && !this.packets.isEmpty() && (p instanceof C0APacketAnimation && this.storePost_C0A.getBoolean() || p instanceof C0EPacketClickWindow && this.storePost_C0E.getBoolean() || p instanceof C02PacketUseEntity && this.storePost_C02.getBoolean())) {
            if (this.storePost_Debug.getBoolean()) {
                LogUtil.addChatMessage("Stored Post �2" + p + "�F Packet! Ready to Send When Pre.");
            }

            this.postFix_StoredPackets.add(p);
            eventSendPacket.setCanceled(true);
        }

    }

    @EventTarget
    public void onEventUpdate(EventUpdate eventUpdate) {
        this.SendStoredPostPackets();
    }

    @EventTarget
    public void onEventReadPacket(EventReadPacket event) {
        if (this.killAura == null) {
            this.killAura = mm.killAura;
        }

        if (mc.thePlayer != null && mc.theWorld != null) {
            if (this.mode.getSelected().equalsIgnoreCase("Packet")) {
                Packet<?> packet = event.getPacket();
                WorldClient theWorld = mc.theWorld;
                if (packet instanceof S14PacketEntity) {
                    this.handleS14PacketEntity(packet, theWorld, event);
                } else {
                    this.handleNonS14Packet(packet, event);
                }

                if (packet instanceof C02PacketUseEntity && (!this.attack_OnlyKillAura.getBoolean() || !mm.killAura.isToggled() && KillAura.target == null)) {
                    this.handleC02PacketUseEntity(packet, theWorld);
                }

                if (this.attack_OnlyKillAura.getBoolean() && mm.killAura.isToggled() && KillAura.target != null) {
                    this.targetEntity = KillAura.target;
                }
            } else if (this.mode.getSelected().equalsIgnoreCase("OldPacket")) {
                if (event.getNetHandler() != null && event.getNetHandler() instanceof OldServerPinger) {
                    return;
                }

                if (mc.theWorld != null) {
                    this.packetListener = event.getNetHandler();
                    if ((double)this.packets.size() >= this.packetLimit_Amount.getValue() && this.limitPacketAmount.getBoolean()) {
                        this.resetPackets(this.packetListener);
                        return;
                    }

                    Class var10 = LegitReach.class;
                    synchronized(LegitReach.class) {
                        Packet<?> p = event.getPacket();
                        Entity entity;
                        EntityLivingBase entityLivingBase;
                        if (p instanceof S14PacketEntity) {
                            S14PacketEntity packetEntity = (S14PacketEntity)p;
                            entity = mc.theWorld.getEntityByID(packetEntity.getEntityId());
                            if (!this.oldPacket_CanAttacked(entity)) {
                                return;
                            }

                            if (entity instanceof EntityLivingBase) {
                                entityLivingBase = (EntityLivingBase)entity;
                                entityLivingBase.realPosX += packetEntity.func_149062_c();
                                entityLivingBase.realPosY += packetEntity.func_149061_d();
                                entityLivingBase.realPosZ += packetEntity.func_149064_e();
                            }
                        }

                        if (p instanceof S18PacketEntityTeleport) {
                            S18PacketEntityTeleport teleportPacket = (S18PacketEntityTeleport)p;
                            entity = mc.theWorld.getEntityByID(teleportPacket.getEntityId());
                            if (!this.oldPacket_CanAttacked(entity)) {
                                return;
                            }

                            if (entity instanceof EntityLivingBase) {
                                entityLivingBase = (EntityLivingBase)entity;
                                entityLivingBase.realPosX = teleportPacket.getX();
                                entityLivingBase.realPosY = teleportPacket.getY();
                                entityLivingBase.realPosZ = teleportPacket.getZ();
                            }
                        }

                        this.entity = null;

                        try {
                            if (mm.killAura.isToggled() && this.oldPacket_CanAttacked(KillAura.target) && KillAura.target != null) {
                                this.entity = KillAura.target;
                            }
                        } catch (Exception var8) {
                            Exception e = var8;
                            e.printStackTrace();
                        }

                        if (this.entity == null) {
                            this.resetPackets(event.getNetHandler());
                            return;
                        }

                        if (mc.theWorld != null && mc.thePlayer != null) {
                            if (this.lastWorld != mc.theWorld) {
                                this.resetPackets(event.getNetHandler());
                                this.lastWorld = mc.theWorld;
                                return;
                            }

                            this.addPackets(p, event);
                        }

                        this.lastWorld = mc.theWorld;
                    }
                }
            }

        }
    }

    private boolean oldPacket_CanAttacked(Entity entity) {
        if (entity == null) {
            return false;
        } else if (this.attack_OnlyKillAura.getBoolean()) {
            return entity == KillAura.target;
        } else {
            if (entity instanceof EntityLivingBase) {
                if (entity.isInvisible()) {
                    return false;
                }

                if (((EntityLivingBase)entity).deathTime > 1) {
                    return false;
                }

                if (entity.isInvisible() && !this.attack_Invisibles.getBoolean()) {
                    return false;
                }

                if (entity instanceof EntityAnimal && !this.attack_Animals.getBoolean()) {
                    return false;
                }

                if (entity instanceof EntityMob && !this.attack_Monsters.getBoolean()) {
                    return false;
                }

                if (entity instanceof EntityPlayer && !this.attack_Players.getBoolean()) {
                    return false;
                }

                if (entity.ticksExisted < 50) {
                    return false;
                }

                if (entity instanceof EntityPlayer && mm.teams.isToggled() && mm.teams.getTeamMates().contains(entity)) {
                    return false;
                }

                if (entity instanceof EntityPlayer && (entity.getName().equals("§aShop") || entity.getName().equals("SHOP") || entity.getName().equals("UPGRADES"))) {
                    return false;
                }

                if (entity.isDead) {
                    return false;
                }

                if (entity instanceof EntityPlayer && mm.antiBot.isToggled() && AntiBot.isServerBot(entity)) {
                    return false;
                }

                if (entity instanceof EntityPlayer && !mm.midClick.noFiends && MidClick.friends.contains(entity.getName())) {
                    return false;
                }
            }

            return entity instanceof EntityLivingBase && entity != mc.thePlayer && (double)mc.thePlayer.getDistanceToEntity(entity) < this.oldPacket_MaximumRange.getValue();
        }
    }

    public void resetPackets(INetHandler netHandler) {
        if (!this.packets.isEmpty()) {
            synchronized(this.packets) {
                for(; !this.packets.isEmpty(); this.packets.remove(this.packets.get(0))) {
                    try {
                        ((Packet)this.packets.get(0)).processPacket(netHandler);
                    } catch (Exception var5) {
                    }
                }
            }
        }

    }

    public void resetAll() {
        if (mc.thePlayer != null && mc.theWorld != null) {
            this.SendStoredPostPackets();
            this.resetPackets(this.packetListener);
        }

        this.oldPacket_BlockPackets = false;
        this.restarted = false;
    }

    public void SendStoredPostPackets() {
        if (PrePostUtil.isPre() && !this.postFix_StoredPackets.isEmpty()) {
            try {
                NetHandlerPlayClient var10001 = mc.thePlayer.sendQueue;
                this.postFix_StoredPackets.forEach(var10001::addToSendQueueDirect);
                if (this.storePost_Debug.getBoolean()) {
                    LogUtil.addChatMessage("§F[§6Backtrack§F]§F[§4StorePost§5Debug§F] Send §2" + this.postFix_StoredPackets.size() + " §FStoredPackets!");
                }

                this.postFix_StoredPackets.clear();
            } catch (NullPointerException var2) {
            } catch (Exception var3) {
                System.err.println("Error Backtrack StorePostPackets Send.");
            }
        }

    }

    public void addPackets(Packet packet, EventReadPacket eventReadPacket) {
        synchronized(this.packets) {
            if (this.blockPacket(packet)) {
                this.packets.add(packet);
                eventReadPacket.setCanceled(true);
            }

        }
    }

    public boolean blockPacket(Packet packet) {
        if (packet instanceof S03PacketTimeUpdate) {
            return this.oldPacket_PacketTimeUpdate.getBoolean();
        } else if (packet instanceof S00PacketKeepAlive) {
            return this.oldPacket_PacketKeepAlive.getBoolean();
        } else if (packet instanceof S12PacketEntityVelocity) {
            return this.oldPacket_PacketVelocity.getBoolean();
        } else if (packet instanceof S27PacketExplosion) {
            return this.oldPacket_PacketVelocityExplosion.getBoolean();
        } else if (packet instanceof S32PacketConfirmTransaction) {
            return this.oldPacket_PacketS32.getBoolean();
        } else if (packet instanceof S19PacketEntityStatus) {
            S19PacketEntityStatus entityStatus = (S19PacketEntityStatus)packet;
            return entityStatus.getOpCode() != 2 || !(mc.theWorld.getEntityByID(entityStatus.getEntityId()) instanceof EntityLivingBase);
        } else {
            return !(packet instanceof S06PacketUpdateHealth) && !(packet instanceof S29PacketSoundEffect) && !(packet instanceof S3EPacketTeams) && !(packet instanceof S0CPacketSpawnPlayer);
        }
    }

    public void handleS14PacketEntity(Packet<?> packet, WorldClient theWorld, EventReadPacket event) {
        S14PacketEntity entityPacket = (S14PacketEntity)packet;
        Entity entity = entityPacket.getEntity(theWorld);
        if (entity instanceof EntityLivingBase) {
            entity.serverPosX += entityPacket.func_149062_c();
            entity.serverPosY += entityPacket.func_149061_d();
            entity.serverPosZ += entityPacket.func_149064_e();
            double x = (double)entity.serverPosX / 32.0;
            double y = (double)entity.serverPosY / 32.0;
            double z = (double)entity.serverPosZ / 32.0;
            boolean isValidTarget = (!this.attack_OnlyKillAura.getBoolean() || this.freezingNeeded) && FightUtil.isValidWithPlayer(entity, 100.0F, this.attack_Invisibles.getBoolean(), this.attack_Players.getBoolean(), this.attack_Animals.getBoolean(), this.attack_Monsters.getBoolean()) || this.killAura.isToggled() && KillAura.target != null && entity == KillAura.target;
            if (isValidTarget) {
                double afterRange = this.calculateAfterRange(x, y, z);
                double beforeRange = this.calculateBeforeRange(entity);
                if (beforeRange <= this.packet_MaxStartRange.getValue() && this.isInRange(afterRange, this.packet_MinRange.getValue(), this.packet_MaxActiveRange.getValue()) && afterRange > beforeRange + 0.02 && ((EntityLivingBase)entity).hurtTime <= this.calculateMaxHurtTime()) {
                    this.handleValidTarget(entity, event);
                    return;
                }
            }

            if (this.freezingNeeded) {
                this.handleFreezing(entity, event);
            } else {
                this.handleNonCancelled(entity, x, y, z, entityPacket, event);
            }
        }
    }

    public void handleNonS14Packet(Packet<?> packet, EventReadPacket event) {
        if (packet instanceof S12PacketEntityVelocity && this.packet_ResetOnVelocity.getBoolean() || packet instanceof S08PacketPlayerPosLook && this.packet_ResetOnLagging.getBoolean()) {
            this.storedPackets.add((Packet<INetHandler>) packet);
            event.setCanceled(true);
            this.releasePackets();
        } else if (this.freezingNeeded && !event.isCanceled()) {
            if (packet instanceof S19PacketEntityStatus && ((S19PacketEntityStatus)packet).logicOpcode == 2) {
                return;
            }

            this.storedPackets.add((Packet<INetHandler>) packet);
            event.setCanceled(true);
        }

    }

    public void handleC02PacketUseEntity(Packet<?> packet, WorldClient theWorld) {
        C02PacketUseEntity useEntityPacket = (C02PacketUseEntity)packet;
        if (useEntityPacket.getAction() == C02PacketUseEntity.Action.ATTACK && this.freezingNeeded) {
            this.targetEntity = useEntityPacket.getEntityFromWorld(theWorld);
        }

    }

    public double calculateAfterRange(double x, double y, double z) {
        AxisAlignedBB afterBB = new AxisAlignedBB(x - 0.4, y - 0.1, z - 0.4, x + 0.4, y + 1.9, z + 0.4);
        Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
        return VecUtil.getNearestPointBB(eyes, afterBB).distanceTo(eyes);
    }

    public double calculateBeforeRange(Entity entity) {
        return EntitiesUtil.getDistanceToEntityBox(mc.thePlayer, entity);
    }

    public boolean isInRange(double value, double minValue, double maxValue) {
        return value >= minValue && value <= maxValue;
    }

    public void handleValidTarget(Entity entity, EventReadPacket event) {
        if (!this.freezingNeeded) {
            this.freezeTimer.reset();
            this.freezingNeeded = true;
        }

        if (!this.targets.contains(entity)) {
            this.targets.add(entity);
        }

        event.setCanceled(true);
    }

    public void handleFreezing(Entity entity, EventReadPacket event) {
        if (!this.targets.contains(entity)) {
            this.targets.add(entity);
        }

        event.setCanceled(true);
    }

    public void handleNonCancelled(Entity entity, double x, double y, double z, S14PacketEntity entityPacket, EventReadPacket event) {
        float f = entityPacket.func_149060_h() ? (float)(entityPacket.func_149066_f() * 360) / 256.0F : entity.rotationYaw;
        float f1 = entityPacket.func_149060_h() ? (float)(entityPacket.func_149063_g() * 360) / 256.0F : entity.rotationPitch;
        entity.setPositionAndRotation2(x, y, z, f, f1, 3, false);
        entity.onGround = entityPacket.onGround;
        event.setCanceled(true);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (this.renderEntity.getBoolean()) {
            if (this.mode.getSelected().equalsIgnoreCase("Packet")) {
                if (!this.freezingNeeded) {
                    return;
                }

                GL11.glPushMatrix();
                GlStateManager.disableAlpha();
                Iterator var2 = this.targets.iterator();

                while(var2.hasNext()) {
                    Entity entity = (Entity)var2.next();
                    this.renderFrozenEntity(entity, event);
                }

                GlStateManager.enableAlpha();
                GlStateManager.resetColor();
                GL11.glPopMatrix();
            }

            if (this.mode.getSelected().equalsIgnoreCase("OldPacket")) {
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                GL11.glEnable(2848);
                GL11.glDisable(2929);
                GL11.glDisable(3553);
                GlStateManager.disableCull();
                GL11.glDepthMask(false);
                if (this.entity != null && this.oldPacket_BlockPackets) {
                    this.render(this.entity);
                }

                GL11.glDepthMask(true);
                GlStateManager.enableCull();
                GL11.glEnable(3553);
                GL11.glEnable(2929);
                GL11.glDisable(3042);
                GL11.glBlendFunc(770, 771);
                GL11.glDisable(2848);
            }

        }
    }

    public void render(EntityLivingBase entity) {
        float red = 0.0F;
        float green = 1.1333333F;
        float blue = 0.0F;
        float lineWidth = 3.0F;
        float alpha = 0.03137255F;
        double d0 = (double)(1.0F - mc.thePlayer.getDistanceToEntity(entity) / 20.0F);
        if (d0 < 0.3) {
            d0 = 0.3;
        }

        lineWidth = (float)((double)lineWidth * d0);
        RenderUtil.drawEntityServerESP(entity, red, green, blue, alpha, 1.0F, lineWidth);
    }

    public void renderFrozenEntity(Entity entity, EventRender3D event) {
        if (entity instanceof EntityOtherPlayerMP) {
            EntityOtherPlayerMP mp = new EntityOtherPlayerMP(mc.theWorld, ((EntityOtherPlayerMP)entity).getGameProfile());
            mp.posX = (double)entity.serverPosX / 32.0;
            mp.posY = (double)entity.serverPosY / 32.0;
            mp.posZ = (double)entity.serverPosZ / 32.0;
            mp.prevPosX = mp.posX;
            mp.prevPosY = mp.posY;
            mp.prevPosZ = mp.posZ;
            mp.lastTickPosX = mp.posX;
            mp.lastTickPosY = mp.posY;
            mp.lastTickPosZ = mp.posZ;
            mp.rotationYaw = entity.rotationYaw;
            mp.rotationPitch = entity.rotationPitch;
            mp.rotationYawHead = ((EntityOtherPlayerMP)entity).rotationYawHead;
            mp.prevRotationYaw = mp.rotationYaw;
            mp.prevRotationPitch = mp.rotationPitch;
            mp.prevRotationYawHead = mp.rotationYawHead;
            mp.swingProgress = ((EntityOtherPlayerMP)entity).swingProgress;
            mp.swingProgressInt = ((EntityOtherPlayerMP)entity).swingProgressInt;
            mc.getRenderManager().renderEntitySimple(mp, mc.getTimer().renderPartialTicks);
        }
    }

    @EventTarget
    public void onEventPostMotion(EventPostMotion event) {
        if (this.freezingNeeded && this.mode.getSelected().equalsIgnoreCase("Packet")) {
            if ((double)this.storedPackets.size() >= this.packetLimit_Amount.getValue() && this.limitPacketAmount.getBoolean()) {
                this.releasePackets();
                return;
            }

            if (this.freezeTimer.reached((long)this.packet_MaxDelay.getValue())) {
                this.releasePackets();
                return;
            }

            if (!this.targets.isEmpty()) {
                boolean shouldRelease = false;
                Iterator var3 = this.targets.iterator();

                while(var3.hasNext()) {
                    Entity entity = (Entity)var3.next();
                    double x = (double)entity.serverPosX / 32.0;
                    double y = (double)entity.serverPosY / 32.0;
                    double z = (double)entity.serverPosZ / 32.0;
                    AxisAlignedBB entityBB = new AxisAlignedBB(x - 0.4, y - 0.1, z - 0.4, x + 0.4, y + 1.9, z + 0.4);
                    double range = entityBB.getLookingTargetRange(mc.thePlayer);
                    if (range == Double.MAX_VALUE) {
                        Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
                        range = VecUtil.getNearestPointBB(eyes, entityBB).distanceTo(eyes) + 0.075;
                    }

                    if (range <= this.packet_MinRange.getValue()) {
                        shouldRelease = true;
                        break;
                    }

                    Entity entity1 = this.targetEntity;
                    if (entity1 == entity && this.freezeTimer.reached((long)this.packet_MinDelay.getValue()) && range >= this.packet_MinReleaseRange.getValue()) {
                        shouldRelease = true;
                        break;
                    }
                }

                if (shouldRelease) {
                    this.releasePackets();
                }
            }
        }

    }

    @EventTarget
    public void onWorld(EventWorld event) {
        this.targetEntity = null;
        this.targets.clear();
        if (event.getWorldClient() == null) {
            this.storedPackets.clear();
        }

    }

    public void releasePackets() {
        this.targetEntity = null;
        INetHandlerPlayClient netHandler = mc.getNetHandler();
        if (!this.storedPackets.isEmpty()) {
            while(!this.storedPackets.isEmpty()) {
                Packet<INetHandler> packet = (Packet)this.storedPackets.remove(0);

                try {
                    try {
                        packet.processPacket(netHandler);
                    } catch (Exception var9) {
                        Exception e = var9;
                        e.printStackTrace();
                    }
                } catch (ThreadQuickExitException var10) {
                }
            }

            while(!this.targets.isEmpty()) {
                Entity entity = (Entity)this.targets.remove(0);
                if (!entity.isDead) {
                    double x = (double)entity.serverPosX / 32.0;
                    double y = (double)entity.serverPosY / 32.0;
                    double z = (double)entity.serverPosZ / 32.0;
                    entity.setPosition(x, y, z);
                }
            }

            this.freezingNeeded = false;
        }
    }

    public int calculateMaxHurtTime() {
        int ping = EntitiesUtil.getPing(mc.thePlayer);
        return (int)(this.packet_MaxHurtTime.getValue() + (double)(this.packet_SyncHurtTime.getBoolean() ? (int)Math.ceil((double)ping / 50.0) : 0));
    }

    public void onEnable() {
        super.onEnable();
        this.resetAll();
    }

    public void onDisable() {
        super.onDisable();
        this.resetAll();
    }

    @EventTarget
    public void onEventWorld(EventWorld eventWorld) {
        this.resetAll();
    }
}


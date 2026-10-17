package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.events.EventReadPacket;
import net.augustus.events.EventSendPacket;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.*;
import net.minecraft.network.play.server.*;

/**
 * CustomDisabler – full packet cancel list (Gothaj port).
 */
public class CustomDisabler extends Module {

    // ===== CLIENT =====
    public final BooleanValue c00 = new BooleanValue(1, "C00 KeepAlive", this, false);
    public final BooleanValue c01 = new BooleanValue(2, "C01 Chat", this, false);
    public final BooleanValue c02 = new BooleanValue(3, "C02 UseEntity", this, false);
    public final BooleanValue c03 = new BooleanValue(4, "C03 Player", this, false);
    public final BooleanValue c07 = new BooleanValue(5, "C07 Digging", this, false);
    public final BooleanValue c08 = new BooleanValue(6, "C08 Placement", this, false);
    public final BooleanValue c09 = new BooleanValue(7, "C09 HeldItem", this, false);
    public final BooleanValue c0a = new BooleanValue(8, "C0A Animation", this, false);
    public final BooleanValue c0b = new BooleanValue(9, "C0B EntityAction", this, false);
    public final BooleanValue c0c = new BooleanValue(10, "C0C Input", this, false);
    public final BooleanValue c0d = new BooleanValue(11, "C0D CloseWindow", this, false);
    public final BooleanValue c0e = new BooleanValue(12, "C0E ClickWindow", this, false);
    public final BooleanValue c0f = new BooleanValue(13, "C0F ConfirmTransaction", this, false);
    public final BooleanValue c10 = new BooleanValue(14, "C10 CreativeInv", this, false);
    public final BooleanValue c11 = new BooleanValue(15, "C11 EnchantItem", this, false);
    public final BooleanValue c12 = new BooleanValue(16, "C12 UpdateSign", this, false);
    public final BooleanValue c13 = new BooleanValue(17, "C13 Abilities", this, false);
    public final BooleanValue c14 = new BooleanValue(18, "C14 TabComplete", this, false);
    public final BooleanValue c15 = new BooleanValue(19, "C15 ClientSettings", this, false);
    public final BooleanValue c16 = new BooleanValue(20, "C16 ClientStatus", this, false);
    public final BooleanValue c17 = new BooleanValue(21, "C17 CustomPayload", this, false);
    public final BooleanValue c18 = new BooleanValue(22, "C18 Spectate", this, false);
    public final BooleanValue c19 = new BooleanValue(23, "C19 ResourcePack", this, false);

    // ===== SERVER =====
    public final BooleanValue s00 = new BooleanValue(30, "S00 KeepAlive", this, false);
    public final BooleanValue s01 = new BooleanValue(31, "S01 JoinGame", this, false);
    public final BooleanValue s02 = new BooleanValue(32, "S02 Chat", this, false);
    public final BooleanValue s03 = new BooleanValue(33, "S03 TimeUpdate", this, false);
    public final BooleanValue s04 = new BooleanValue(34, "S04 Equipment", this, false);
    public final BooleanValue s05 = new BooleanValue(35, "S05 SpawnPosition", this, false);
    public final BooleanValue s06 = new BooleanValue(36, "S06 UpdateHealth", this, false);
    public final BooleanValue s07 = new BooleanValue(37, "S07 Respawn", this, false);
    public final BooleanValue s08 = new BooleanValue(38, "S08 PosLook", this, false);
    public final BooleanValue s09 = new BooleanValue(39, "S09 HeldItem", this, false);
    public final BooleanValue s0a = new BooleanValue(40, "S0A UseBed", this, false);
    public final BooleanValue s0b = new BooleanValue(41, "S0B Animation", this, false);
    public final BooleanValue s0c = new BooleanValue(42, "S0C SpawnPlayer", this, false);
    public final BooleanValue s0d = new BooleanValue(43, "S0D CollectItem", this, false);
    public final BooleanValue s0e = new BooleanValue(44, "S0E SpawnObject", this, false);
    public final BooleanValue s0f = new BooleanValue(45, "S0F SpawnMob", this, false);
    public final BooleanValue s10 = new BooleanValue(46, "S10 SpawnPainting", this, false);
    public final BooleanValue s11 = new BooleanValue(47, "S11 SpawnXPOrb", this, false);
    public final BooleanValue s12 = new BooleanValue(48, "S12 Velocity", this, false);
    public final BooleanValue s13 = new BooleanValue(49, "S13 DestroyEntities", this, false);
    public final BooleanValue s14 = new BooleanValue(50, "S14 Entity", this, false);
    public final BooleanValue s18 = new BooleanValue(51, "S18 EntityTeleport", this, false);
    public final BooleanValue s19 = new BooleanValue(52, "S19 EntityHeadLook", this, false);
    public final BooleanValue s1b = new BooleanValue(53, "S1B EntityAttach", this, false);
    public final BooleanValue s1c = new BooleanValue(54, "S1C EntityMetadata", this, false);
    public final BooleanValue s1d = new BooleanValue(55, "S1D EntityEffect", this, false);
    public final BooleanValue s1e = new BooleanValue(56, "S1E RemoveEffect", this, false);
    public final BooleanValue s1f = new BooleanValue(57, "S1F SetExperience", this, false);
    public final BooleanValue s20 = new BooleanValue(58, "S20 EntityProperties", this, false);
    public final BooleanValue s21 = new BooleanValue(59, "S21 ChunkData", this, false);
    public final BooleanValue s22 = new BooleanValue(60, "S22 MultiBlockChange", this, false);
    public final BooleanValue s23 = new BooleanValue(61, "S23 BlockChange", this, false);
    public final BooleanValue s24 = new BooleanValue(62, "S24 BlockAction", this, false);
    public final BooleanValue s25 = new BooleanValue(63, "S25 BlockBreakAnim", this, false);
    public final BooleanValue s26 = new BooleanValue(64, "S26 MapChunkBulk", this, false);
    public final BooleanValue s27 = new BooleanValue(65, "S27 Explosion", this, false);
    public final BooleanValue s28 = new BooleanValue(66, "S28 Effect", this, false);
    public final BooleanValue s29 = new BooleanValue(67, "S29 SoundEffect", this, false);
    public final BooleanValue s2a = new BooleanValue(68, "S2A Particles", this, false);
    public final BooleanValue s2b = new BooleanValue(69, "S2B GameState", this, false);
    public final BooleanValue s2c = new BooleanValue(70, "S2C SpawnGlobal", this, false);
    public final BooleanValue s2d = new BooleanValue(71, "S2D OpenWindow", this, false);
    public final BooleanValue s2e = new BooleanValue(72, "S2E CloseWindow", this, false);
    public final BooleanValue s2f = new BooleanValue(73, "S2F SetSlot", this, false);
    public final BooleanValue s30 = new BooleanValue(74, "S30 WindowItems", this, false);
    public final BooleanValue s31 = new BooleanValue(75, "S31 WindowProperty", this, false);
    public final BooleanValue s32 = new BooleanValue(76, "S32 ConfirmTransaction", this, false);
    public final BooleanValue s33 = new BooleanValue(77, "S33 UpdateSign", this, false);
    public final BooleanValue s34 = new BooleanValue(78, "S34 Maps", this, false);
    public final BooleanValue s35 = new BooleanValue(79, "S35 TileEntity", this, false);
    public final BooleanValue s36 = new BooleanValue(80, "S36 SignEditor", this, false);
    public final BooleanValue s37 = new BooleanValue(81, "S37 Statistics", this, false);
    public final BooleanValue s38 = new BooleanValue(82, "S38 PlayerList", this, false);
    public final BooleanValue s39 = new BooleanValue(83, "S39 Abilities", this, false);
    public final BooleanValue s3a = new BooleanValue(84, "S3A TabComplete", this, false);
    public final BooleanValue s3b = new BooleanValue(85, "S3B ScoreboardObj", this, false);
    public final BooleanValue s3c = new BooleanValue(86, "S3C UpdateScore", this, false);
    public final BooleanValue s3d = new BooleanValue(87, "S3D DisplayScoreboard", this, false);
    public final BooleanValue s3e = new BooleanValue(88, "S3E Teams", this, false);
    public final BooleanValue s3f = new BooleanValue(89, "S3F CustomPayload", this, false);
    public final BooleanValue s40 = new BooleanValue(90, "S40 Disconnect", this, false);
    public final BooleanValue s41 = new BooleanValue(91, "S41 Difficulty", this, false);
    public final BooleanValue s42 = new BooleanValue(92, "S42 CombatEvent", this, false);
    public final BooleanValue s43 = new BooleanValue(93, "S43 Camera", this, false);
    public final BooleanValue s44 = new BooleanValue(94, "S44 WorldBorder", this, false);
    public final BooleanValue s45 = new BooleanValue(95, "S45 Title", this, false);

    public CustomDisabler() {
        super("CustomDisabler", new Color(80, 140, 200), Categorys.MISC);
    }

    @EventTarget
    public void onSend(EventSendPacket e) {
        if (!isToggled()) return;
        Packet<?> p = e.getPacket();

        if (p instanceof C00PacketKeepAlive && c00.getBoolean()
                || p instanceof C01PacketChatMessage && c01.getBoolean()
                || p instanceof C02PacketUseEntity && c02.getBoolean()
                || p instanceof C03PacketPlayer && c03.getBoolean()
                || p instanceof C07PacketPlayerDigging && c07.getBoolean()
                || p instanceof C08PacketPlayerBlockPlacement && c08.getBoolean()
                || p instanceof C09PacketHeldItemChange && c09.getBoolean()
                || p instanceof C0APacketAnimation && c0a.getBoolean()
                || p instanceof C0BPacketEntityAction && c0b.getBoolean()
                || p instanceof C0CPacketInput && c0c.getBoolean()
                || p instanceof C0DPacketCloseWindow && c0d.getBoolean()
                || p instanceof C0EPacketClickWindow && c0e.getBoolean()
                || p instanceof C0FPacketConfirmTransaction && c0f.getBoolean()
                || p instanceof C10PacketCreativeInventoryAction && c10.getBoolean()
                || p instanceof C11PacketEnchantItem && c11.getBoolean()
                || p instanceof C12PacketUpdateSign && c12.getBoolean()
                || p instanceof C13PacketPlayerAbilities && c13.getBoolean()
                || p instanceof C14PacketTabComplete && c14.getBoolean()
                || p instanceof C15PacketClientSettings && c15.getBoolean()
                || p instanceof C16PacketClientStatus && c16.getBoolean()
                || p instanceof C17PacketCustomPayload && c17.getBoolean()
                || p instanceof C18PacketSpectate && c18.getBoolean()
                || p instanceof C19PacketResourcePackStatus && c19.getBoolean()) {
            e.setCanceled(true);
        }
    }

    @EventTarget
    public void onRead(EventReadPacket e) {
        if (!isToggled()) return;
        Packet<?> p = e.getPacket();

        if (p instanceof S00PacketKeepAlive && s00.getBoolean()
                || p instanceof S01PacketJoinGame && s01.getBoolean()
                || p instanceof S02PacketChat && s02.getBoolean()
                || p instanceof S03PacketTimeUpdate && s03.getBoolean()
                || p instanceof S04PacketEntityEquipment && s04.getBoolean()
                || p instanceof S05PacketSpawnPosition && s05.getBoolean()
                || p instanceof S06PacketUpdateHealth && s06.getBoolean()
                || p instanceof S07PacketRespawn && s07.getBoolean()
                || p instanceof S08PacketPlayerPosLook && s08.getBoolean()
                || p instanceof S09PacketHeldItemChange && s09.getBoolean()
                || p instanceof S0APacketUseBed && s0a.getBoolean()
                || p instanceof S0BPacketAnimation && s0b.getBoolean()
                || p instanceof S0CPacketSpawnPlayer && s0c.getBoolean()
                || p instanceof S0DPacketCollectItem && s0d.getBoolean()
                || p instanceof S0EPacketSpawnObject && s0e.getBoolean()
                || p instanceof S0FPacketSpawnMob && s0f.getBoolean()
                || p instanceof S10PacketSpawnPainting && s10.getBoolean()
                || p instanceof S11PacketSpawnExperienceOrb && s11.getBoolean()
                || p instanceof S12PacketEntityVelocity && s12.getBoolean()
                || p instanceof S13PacketDestroyEntities && s13.getBoolean()
                || p instanceof S14PacketEntity && s14.getBoolean()
                || p instanceof S18PacketEntityTeleport && s18.getBoolean()
                || p instanceof S19PacketEntityHeadLook && s19.getBoolean()
                || p instanceof S1BPacketEntityAttach && s1b.getBoolean()
                || p instanceof S1CPacketEntityMetadata && s1c.getBoolean()
                || p instanceof S1DPacketEntityEffect && s1d.getBoolean()
                || p instanceof S1EPacketRemoveEntityEffect && s1e.getBoolean()
                || p instanceof S1FPacketSetExperience && s1f.getBoolean()
                || p instanceof S20PacketEntityProperties && s20.getBoolean()
                || p instanceof S21PacketChunkData && s21.getBoolean()
                || p instanceof S22PacketMultiBlockChange && s22.getBoolean()
                || p instanceof S23PacketBlockChange && s23.getBoolean()
                || p instanceof S24PacketBlockAction && s24.getBoolean()
                || p instanceof S25PacketBlockBreakAnim && s25.getBoolean()
                || p instanceof S26PacketMapChunkBulk && s26.getBoolean()
                || p instanceof S27PacketExplosion && s27.getBoolean()
                || p instanceof S28PacketEffect && s28.getBoolean()
                || p instanceof S29PacketSoundEffect && s29.getBoolean()
                || p instanceof S2APacketParticles && s2a.getBoolean()
                || p instanceof S2BPacketChangeGameState && s2b.getBoolean()
                || p instanceof S2CPacketSpawnGlobalEntity && s2c.getBoolean()
                || p instanceof S2DPacketOpenWindow && s2d.getBoolean()
                || p instanceof S2EPacketCloseWindow && s2e.getBoolean()
                || p instanceof S2FPacketSetSlot && s2f.getBoolean()
                || p instanceof S30PacketWindowItems && s30.getBoolean()
                || p instanceof S31PacketWindowProperty && s31.getBoolean()
                || p instanceof S32PacketConfirmTransaction && s32.getBoolean()
                || p instanceof S33PacketUpdateSign && s33.getBoolean()
                || p instanceof S34PacketMaps && s34.getBoolean()
                || p instanceof S35PacketUpdateTileEntity && s35.getBoolean()
                || p instanceof S36PacketSignEditorOpen && s36.getBoolean()
                || p instanceof S37PacketStatistics && s37.getBoolean()
                || p instanceof S38PacketPlayerListItem && s38.getBoolean()
                || p instanceof S39PacketPlayerAbilities && s39.getBoolean()
                || p instanceof S3APacketTabComplete && s3a.getBoolean()
                || p instanceof S3BPacketScoreboardObjective && s3b.getBoolean()
                || p instanceof S3CPacketUpdateScore && s3c.getBoolean()
                || p instanceof S3DPacketDisplayScoreboard && s3d.getBoolean()
                || p instanceof S3EPacketTeams && s3e.getBoolean()
                || p instanceof S3FPacketCustomPayload && s3f.getBoolean()
                || p instanceof S40PacketDisconnect && s40.getBoolean()
                || p instanceof S41PacketServerDifficulty && s41.getBoolean()
                || p instanceof S42PacketCombatEvent && s42.getBoolean()
                || p instanceof S43PacketCamera && s43.getBoolean()
                || p instanceof S44PacketWorldBorder && s44.getBoolean()
                || p instanceof S45PacketTitle && s45.getBoolean()) {
            e.setCanceled(true);
        }
    }
}

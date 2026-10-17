package net.augustus;

import java.awt.Color;
import java.io.IOException;
import java.net.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import org.lwjgl.opengl.Display;

import lombok.Getter;
import lombok.Setter;
import me.jDev.xenza.files.Converter;
import net.augustus.clickgui.ClickGui;
import net.augustus.clickgui.SettingSorter;
import net.augustus.commands.CommandManager;
import net.augustus.font.testfontbase.FontUtil;
import net.augustus.modules.Manager;
import net.augustus.modules.ModuleManager;
import net.augustus.settings.SettingsManager;
import net.augustus.ui.augustusmanager.AugustusSounds;
import net.augustus.utils.BlockUtil;
import net.augustus.utils.ColorUtil;
import net.augustus.utils.YawPitchHelper;
import net.augustus.utils.shader.BackgroundShaderUtil;
import net.augustus.utils.skid.lorious.font.Fonts;
import net.lenni0451.eventapi.manager.EventManager;
import viamcp.ViaMCP;

@Getter
@Setter
public class Augustus {
	private static final Augustus instance = new Augustus();
	private String name = null;
	private String version = "r1.2";
	private String dev = null;
	private final Color clientColor = new Color(41, 146, 222);
	private List<String> lastAlts = new ArrayList<>();
	private static final ScheduledExecutorService ex = Executors.newScheduledThreadPool(4);
	private final Manager manager = new Manager();
	private ModuleManager moduleManager;
	private SettingsManager settingsManager;
	private CommandManager commandManager;
	private ClickGui clickGui;
	private Converter converter;
	private BackgroundShaderUtil backgroundShaderUtil;
	private float shaderSpeed = 1800.0F;
	private SettingSorter settingSorter;
	private YawPitchHelper yawPitchHelper;
	public String uid = "";
	private BlockUtil blockUtil;
	private Fonts loriousFontService;
	private Proxy proxy;
	private ColorUtil colorUtil;
	private String apiBinding;
	public Boolean showedUpdate;
	public double latestVersion;

	public static Augustus getInstance() {
		return instance;
	}

	public static ScheduledExecutorService getExecutor() {
		return ex;
	}

	public void preStart() {
		Path dir = Paths.get("gugustus/configs");
		if (!Files.exists(dir)) {
			try {
				Files.createDirectories(dir);
			} catch (IOException var2) {
				var2.printStackTrace();
			}
		}
	}

	public void start() {
		name = "gugustus";
		dev = "ModdinMC/Sylozyuui1";
		Display.setTitle("Gugustus Recode " + this.getVersion());
		System.out.println("Starting Client...");
		FontUtil.bootstrap();
		this.loriousFontService = new Fonts();
		this.loriousFontService.bootstrap();
		this.colorUtil = new ColorUtil();
		this.yawPitchHelper = new YawPitchHelper();
		this.settingsManager = new SettingsManager();
		this.moduleManager = new ModuleManager();
		this.commandManager = new CommandManager();
		this.clickGui = new ClickGui("ClickGui");
		this.converter = new Converter();
		this.converter.settingReader(this.settingsManager.getStgs());
		this.converter.settingSaver(this.settingsManager.getStgs());
		this.converter.moduleReader(this.moduleManager.getModules());
		this.converter.readLastAlts();
//      this.converter.clickGuiLoader(this.clickGui.getCategoryButtons());
		this.backgroundShaderUtil = new BackgroundShaderUtil();
		this.settingSorter = new SettingSorter();
		AugustusSounds.currentSound = this.converter.readSound();
		this.blockUtil = new BlockUtil();
		EventManager.register(this.settingSorter);
		EventManager.register(this);
		try {
			ViaMCP.getInstance().start();
		} catch (Exception var2) {
			var2.printStackTrace();
		}
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getVersion() {
		return this.version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public String getDev() {
		return this.dev;
	}

	public void setDev(String dev) {
		this.dev = dev;
	}

	public List<String> getLastAlts() {
		return this.lastAlts;
	}

	public void setLastAlts(List<String> lastAlts) {
		this.lastAlts = lastAlts;
	}

	public ModuleManager getModuleManager() {
		return this.moduleManager;
	}

	public void setModuleManager(ModuleManager moduleManager) {
		this.moduleManager = moduleManager;
	}

	public SettingsManager getSettingsManager() {
		return this.settingsManager;
	}

	public void setSettingsManager(SettingsManager settingsManager) {
		this.settingsManager = settingsManager;
	}

	public CommandManager getCommandManager() {
		return this.commandManager;
	}

	public void setCommandManager(CommandManager commandManager) {
		this.commandManager = commandManager;
	}

	public ClickGui getClickGui() {
		return this.clickGui;
	}

	public void setClickGui(ClickGui clickGui) {
		this.clickGui = clickGui;
	}

	public Converter getConverter() {
		return this.converter;
	}

	public void setConverter(Converter converter) {
		this.converter = converter;
	}

	public BackgroundShaderUtil getBackgroundShaderUtil() {
		return this.backgroundShaderUtil;
	}

	public void setBackgroundShaderUtil(BackgroundShaderUtil backgroundShaderUtil) {
		this.backgroundShaderUtil = backgroundShaderUtil;
	}

	public float getShaderSpeed() {
		return this.shaderSpeed;
	}

	public void setShaderSpeed(float shaderSpeed) {
		this.shaderSpeed = shaderSpeed;
	}

	public SettingSorter getSettingSorter() {
		return this.settingSorter;
	}

	public void setSettingSorter(SettingSorter settingSorter) {
		this.settingSorter = settingSorter;
	}

	public YawPitchHelper getYawPitchHelper() {
		return this.yawPitchHelper;
	}

	public void setYawPitchHelper(YawPitchHelper yawPitchHelper) {
		this.yawPitchHelper = yawPitchHelper;
	}

	public String getUid() {
		return this.uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public BlockUtil getBlockUtil() {
		return this.blockUtil;
	}

	public void setBlockUtil(BlockUtil blockUtil) {
		this.blockUtil = blockUtil;
	}

	public Fonts getLoriousFontService() {
		return this.loriousFontService;
	}

	public void setLoriousFontService(Fonts loriousFontService) {
		this.loriousFontService = loriousFontService;
	}

	public Proxy getProxy() {
		return this.proxy;
	}

	public void setProxy(Proxy proxy) {
		this.proxy = proxy;
	}

	public ColorUtil getColorUtil() {
		return this.colorUtil;
	}

	public void setColorUtil(ColorUtil colorUtil) {
		this.colorUtil = colorUtil;
	}

	public Color getClientColor() {
		return this.clientColor;
	}

	public Manager getManager() {
		return this.manager;
	}


	public String getApiBinding() {
		return this.apiBinding;
	}

	public void setApiBinding(String apiBinding) {
		this.apiBinding = apiBinding;
	}

}


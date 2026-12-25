package net.create12;

import net.create12.config.CreateConfig;
import net.create12.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = Create12.MODID, name = Create12.NAME, version = Create12.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class Create12 {

	public static final String MODID = "create";
	public static final String NAME = "Create (1.12.2 port)";
	public static final String VERSION = "0.1.0";

	public static final Logger LOGGER = LogManager.getLogger(NAME);

	@SidedProxy(clientSide = "net.create12.proxy.ClientProxy", serverSide = "net.create12.proxy.CommonProxy")
	public static CommonProxy proxy;

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		CreateConfig.load(event.getSuggestedConfigurationFile());
		proxy.preInit(event);
	}

	@Mod.EventHandler
	public void init(FMLInitializationEvent event) {
		proxy.init(event);
	}

	@Mod.EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		proxy.postInit(event);
	}
}

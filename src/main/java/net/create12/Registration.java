package net.create12;

import net.create12.kinetics.crank.HandCrankTileEntity;
import net.create12.kinetics.gearbox.GearboxTileEntity;
import net.create12.kinetics.motor.CreativeMotorTileEntity;
import net.create12.kinetics.transmission.ClutchTileEntity;
import net.create12.kinetics.transmission.GearshiftTileEntity;
import net.create12.kinetics.waterwheel.WaterWheelTileEntity;
import net.create12.kinetics.simpleRelays.SimpleKineticTileEntity;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

/**
 * Регистрация блоков, предметов и TileEntity.
 */
@Mod.EventBusSubscriber(modid = Create12.MODID)
public class Registration {

	@SubscribeEvent
	public static void registerBlocks(RegistryEvent.Register<Block> event) {
		event.getRegistry().registerAll(AllBlocks.ALL);
		GameRegistry.registerTileEntity(SimpleKineticTileEntity.class, new ResourceLocation(Create12.MODID, "simple_kinetic"));
		GameRegistry.registerTileEntity(CreativeMotorTileEntity.class, new ResourceLocation(Create12.MODID, "creative_motor"));
		GameRegistry.registerTileEntity(GearboxTileEntity.class, new ResourceLocation(Create12.MODID, "gearbox"));
		GameRegistry.registerTileEntity(ClutchTileEntity.class, new ResourceLocation(Create12.MODID, "clutch"));
		GameRegistry.registerTileEntity(GearshiftTileEntity.class, new ResourceLocation(Create12.MODID, "gearshift"));
		GameRegistry.registerTileEntity(WaterWheelTileEntity.class, new ResourceLocation(Create12.MODID, "water_wheel"));
		GameRegistry.registerTileEntity(HandCrankTileEntity.class, new ResourceLocation(Create12.MODID, "hand_crank"));
	}

	@SubscribeEvent
	public static void registerItems(RegistryEvent.Register<Item> event) {
		for (Block block : AllBlocks.ALL)
			event.getRegistry().register(new ItemBlock(block).setRegistryName(block.getRegistryName()));
		event.getRegistry().registerAll(AllItems.ALL);
	}
}

package net.create12;

import net.create12.kinetics.base.BlockStressValues;
import net.create12.kinetics.crank.HandCrankBlock;
import net.create12.kinetics.gearbox.GearboxBlock;
import net.create12.kinetics.transmission.ClutchBlock;
import net.create12.kinetics.waterwheel.WaterWheelBlock;
import net.create12.kinetics.transmission.GearshiftBlock;
import net.create12.kinetics.motor.CreativeMotorBlock;
import net.create12.kinetics.simpleRelays.CogWheelBlock;
import net.create12.kinetics.simpleRelays.ShaftBlock;
import net.create12.block.SimpleBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

public class AllBlocks {

	public static final ShaftBlock SHAFT = named(new ShaftBlock(), "shaft");
	public static final CogWheelBlock COGWHEEL = named(CogWheelBlock.small(), "cogwheel");
	public static final CogWheelBlock LARGE_COGWHEEL = named(CogWheelBlock.large(), "large_cogwheel");
	public static final CreativeMotorBlock CREATIVE_MOTOR = named(new CreativeMotorBlock(), "creative_motor");

	public static final GearboxBlock GEARBOX = named(new GearboxBlock(), "gearbox");
	public static final ClutchBlock CLUTCH = named(new ClutchBlock(), "clutch");
	public static final GearshiftBlock GEARSHIFT = named(new GearshiftBlock(), "gearshift");
	public static final HandCrankBlock HAND_CRANK = named(new HandCrankBlock(), "hand_crank");

	public static final WaterWheelBlock WATER_WHEEL = named(new WaterWheelBlock(), "water_wheel");

	public static final Block ANDESITE_CASING = named(new SimpleBlock(Material.WOOD, SoundType.WOOD, 2f, "axe"), "andesite_casing");
	public static final Block ANDESITE_ALLOY_BLOCK = named(new SimpleBlock(Material.ROCK, SoundType.STONE, 3f, "pickaxe"), "andesite_alloy_block");

	static {
		BlockStressValues.setCapacity(CREATIVE_MOTOR, 16384);
		BlockStressValues.setCapacity(HAND_CRANK, 8);
		BlockStressValues.setCapacity(WATER_WHEEL, 32);
	}

	public static final Block[] ALL = { SHAFT, COGWHEEL, LARGE_COGWHEEL, GEARBOX, CLUTCH, GEARSHIFT, HAND_CRANK,
		CREATIVE_MOTOR, WATER_WHEEL, ANDESITE_CASING, ANDESITE_ALLOY_BLOCK };

	private static <T extends Block> T named(T block, String name) {
		block.setRegistryName(Create12.MODID, name);
		block.setUnlocalizedName(Create12.MODID + "." + name);
		return block;
	}
}

package net.create12.kinetics.base;

import java.util.HashMap;
import java.util.Map;

import net.create12.config.CreateConfig;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;

/**
 * Значения нагрузки (impact, на 1 RPM) и ёмкости (capacity, на 1 RPM) блоков.
 * Заполняется из AllBlocks; позже можно вынести в конфиг.
 */
public class BlockStressValues {

	private static final Map<ResourceLocation, Double> IMPACTS = new HashMap<>();
	private static final Map<ResourceLocation, Double> CAPACITIES = new HashMap<>();

	public static void setImpact(Block block, double value) {
		IMPACTS.put(block.getRegistryName(), value);
	}

	public static void setCapacity(Block block, double value) {
		CAPACITIES.put(block.getRegistryName(), value);
	}

	public static double getImpact(Block block) {
		Double v = IMPACTS.get(block.getRegistryName());
		return v == null ? 0 : v * CreateConfig.stressImpactMultiplier;
	}

	public static double getCapacity(Block block) {
		Double v = CAPACITIES.get(block.getRegistryName());
		return v == null ? 0 : v * CreateConfig.stressCapacityMultiplier;
	}
}

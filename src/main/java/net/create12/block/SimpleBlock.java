package net.create12.block;

import net.create12.CreateTab;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/**
 * Обычный полный блок без логики (корпуса, блоки материалов).
 */
public class SimpleBlock extends Block {

	public SimpleBlock(Material material, SoundType sound, float hardness, String tool) {
		super(material);
		setCreativeTab(CreateTab.INSTANCE);
		setSoundType(sound);
		setHardness(hardness);
		setResistance(hardness * 2);
		setHarvestLevel(tool, 0);
	}
}

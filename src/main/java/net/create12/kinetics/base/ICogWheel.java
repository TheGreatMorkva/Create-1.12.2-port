package net.create12.kinetics.base;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;

/**
 * Маркер для шестерён. Малые шестерни цепляются друг за друга под прямым углом,
 * большие — по диагонали и соединяются с малыми в плоскости вращения.
 */
public interface ICogWheel extends IRotate {

	default boolean isLargeCog() {
		return false;
	}

	default boolean isSmallCog() {
		return !isLargeCog();
	}

	static boolean isSmallCog(IBlockState state) {
		Block b = state.getBlock();
		return b instanceof ICogWheel && ((ICogWheel) b).isSmallCog();
	}

	static boolean isLargeCog(IBlockState state) {
		Block b = state.getBlock();
		return b instanceof ICogWheel && ((ICogWheel) b).isLargeCog();
	}

	static boolean isDedicatedCogWheel(Block block) {
		return block instanceof ICogWheel;
	}
}

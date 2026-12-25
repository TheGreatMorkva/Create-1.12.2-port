package net.create12.kinetics.transmission;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Муфта: по сигналу редстоуна отключает выходную сторону от входной.
 */
public class ClutchBlock extends GearshiftBlock {

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new ClutchTileEntity();
	}

	@Override
	public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
		if (world.isRemote)
			return;

		boolean previouslyPowered = state.getValue(POWERED);
		if (previouslyPowered != world.isBlockPowered(pos)) {
			world.setBlockState(pos, state.cycleProperty(POWERED), 2);
			detachKinetics(world, pos, previouslyPowered);
		}
	}
}

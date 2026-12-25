package net.create12.kinetics.simpleRelays;

import net.create12.kinetics.base.RotatedPillarKineticBlock;
import net.create12.util.AxisUtil;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class ShaftBlock extends RotatedPillarKineticBlock {

	public ShaftBlock() {
		super(Material.WOOD, SoundType.WOOD);
		setHarvestLevel("axe", 0);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new SimpleKineticTileEntity();
	}

	@Override
	public boolean hasShaftTowards(IBlockAccess world, BlockPos pos, IBlockState state, EnumFacing face) {
		return face.getAxis() == state.getValue(AXIS);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		return AxisUtil.pole(state.getValue(AXIS), 5, 11);
	}
}

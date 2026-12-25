package net.create12.kinetics.simpleRelays;

import net.create12.kinetics.base.ICogWheel;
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

public class CogWheelBlock extends RotatedPillarKineticBlock implements ICogWheel {

	private final boolean large;

	public CogWheelBlock(boolean large) {
		super(Material.WOOD, SoundType.WOOD);
		this.large = large;
		setHarvestLevel("axe", 0);
	}

	public static CogWheelBlock small() {
		return new CogWheelBlock(false);
	}

	public static CogWheelBlock large() {
		return new CogWheelBlock(true);
	}

	@Override
	public boolean isLargeCog() {
		return large;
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
		EnumFacing.Axis axis = state.getValue(AXIS);
		return large ? AxisUtil.plate(axis, 0, 16, 6, 10) : AxisUtil.plate(axis, 2, 14, 6, 10);
	}
}

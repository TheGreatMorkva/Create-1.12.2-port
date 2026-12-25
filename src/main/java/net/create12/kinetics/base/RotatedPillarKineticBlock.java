package net.create12.kinetics.base;

import net.create12.util.AxisUtil;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing.Axis;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Кинетический блок с осью X/Y/Z (валы, шестерни).
 */
public abstract class RotatedPillarKineticBlock extends KineticBlock {

	public static final PropertyEnum<Axis> AXIS = BlockRotatedPillar.AXIS;

	protected RotatedPillarKineticBlock(Material material, SoundType sound) {
		super(material, sound);
		setDefaultState(blockState.getBaseState().withProperty(AXIS, Axis.Y));
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, AXIS);
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(AXIS).ordinal();
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		Axis[] axes = Axis.values();
		return getDefaultState().withProperty(AXIS, axes[Math.abs(meta) % axes.length]);
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY,
		float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
		return getDefaultState().withProperty(AXIS, facing.getAxis());
	}

	@Override
	public Axis getRotationAxis(IBlockState state) {
		return state.getValue(AXIS);
	}

	@Override
	public IBlockState withRotation(IBlockState state, net.minecraft.util.Rotation rot) {
		switch (rot) {
		case COUNTERCLOCKWISE_90:
		case CLOCKWISE_90:
			switch (state.getValue(AXIS)) {
			case X:
				return state.withProperty(AXIS, Axis.Z);
			case Z:
				return state.withProperty(AXIS, Axis.X);
			default:
				return state;
			}
		default:
			return state;
		}
	}

	@Override
	protected IBlockState getRotatedBlockState(IBlockState state, EnumFacing face) {
		Axis current = state.getValue(AXIS);
		if (current == face.getAxis())
			return state;
		return state.withProperty(AXIS, AxisUtil.other(current, face.getAxis()));
	}
}

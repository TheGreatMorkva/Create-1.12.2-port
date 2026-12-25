package net.create12.kinetics.base;

import net.minecraft.block.BlockDirectional;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Кинетический блок с направлением (моторы и т.п.). Ось вращения совпадает с направлением.
 */
public abstract class DirectionalKineticBlock extends KineticBlock {

	public static final PropertyDirection FACING = BlockDirectional.FACING;

	protected DirectionalKineticBlock(Material material, SoundType sound) {
		super(material, sound);
		setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, FACING);
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(FACING).getIndex();
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		return getDefaultState().withProperty(FACING, EnumFacing.getFront(meta));
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY,
		float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
		// как в оригинале: мотор смотрит валом в сторону, куда смотрит игрок
		EnumFacing look = EnumFacing.getDirectionFromEntityLiving(pos, placer);
		return getDefaultState().withProperty(FACING, placer != null && placer.isSneaking() ? look.getOpposite() : look);
	}

	@Override
	public EnumFacing.Axis getRotationAxis(IBlockState state) {
		return state.getValue(FACING).getAxis();
	}

	@Override
	public IBlockState withRotation(IBlockState state, Rotation rot) {
		return state.withProperty(FACING, rot.rotate(state.getValue(FACING)));
	}

	@Override
	public IBlockState withMirror(IBlockState state, Mirror mirror) {
		return state.withRotation(mirror.toRotation(state.getValue(FACING)));
	}

	@Override
	protected IBlockState getRotatedBlockState(IBlockState state, EnumFacing face) {
		EnumFacing current = state.getValue(FACING);
		if (current.getAxis() == face.getAxis())
			return state;
		return state.withProperty(FACING, current.rotateAround(face.getAxis()));
	}
}

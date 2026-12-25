package net.create12.kinetics.crank;

import net.create12.kinetics.base.DirectionalKineticBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import net.create12.util.AxisUtil;

/**
 * Ручной привод: ПКМ крутит ручку (32 RPM), Shift+ПКМ крутит в обратную сторону.
 */
public class HandCrankBlock extends DirectionalKineticBlock {

	/** Расход сытости за один оборот на единицу скорости (как crankHungerMultiplier оригинала). */
	private static final float HUNGER_MULTIPLIER = 0.01f;

	private static final AxisAlignedBB SHAPE_UP = new AxisAlignedBB(1 / 16d, 0, 1 / 16d, 15 / 16d, 8 / 16d, 15 / 16d);

	public HandCrankBlock() {
		super(Material.WOOD, SoundType.WOOD);
		setHarvestLevel("axe", 0);
	}

	public int getRotationSpeed() {
		return 32;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new HandCrankTileEntity();
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
		EnumFacing side, float hitX, float hitY, float hitZ) {
		if (player.isSpectator())
			return false;
		if (hand != EnumHand.MAIN_HAND)
			return false;

		TileEntity te = world.getTileEntity(pos);
		if (te instanceof HandCrankTileEntity)
			((HandCrankTileEntity) te).turn(player.isSneaking());

		if (!world.isRemote)
			player.addExhaustion(getRotationSpeed() * HUNGER_MULTIPLIER);
		return true;
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY,
		float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
		return getDefaultState().withProperty(FACING, facing);
	}

	private boolean isSupported(IBlockAccess world, BlockPos pos, EnumFacing facing) {
		BlockPos neighbourPos = pos.offset(facing.getOpposite());
		IBlockState neighbour = world.getBlockState(neighbourPos);
		return neighbour.getCollisionBoundingBox(world, neighbourPos) != Block.NULL_AABB;
	}

	@Override
	public boolean canPlaceBlockOnSide(World world, BlockPos pos, EnumFacing side) {
		return isSupported(world, pos, side) && super.canPlaceBlockOnSide(world, pos, side);
	}

	@Override
	public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
		if (world.isRemote)
			return;
		EnumFacing facing = state.getValue(FACING);
		if (fromPos.equals(pos.offset(facing.getOpposite())) && !isSupported(world, pos, facing))
			world.destroyBlock(pos, true);
	}

	@Override
	public boolean hasShaftTowards(IBlockAccess world, BlockPos pos, IBlockState state, EnumFacing face) {
		return face == state.getValue(FACING).getOpposite();
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		return AxisUtil.orientFromUp(SHAPE_UP, state.getValue(FACING));
	}
}

package net.create12.kinetics.transmission;

import net.create12.kinetics.base.KineticTileEntity;
import net.create12.kinetics.base.RotatedPillarKineticBlock;
import net.create12.kinetics.base.RotationPropagator;
import net.create12.util.TickScheduler;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Gearshift: по сигналу редстоуна разворачивает вращение на выходной стороне.
 */
public class GearshiftBlock extends RotatedPillarKineticBlock {

	public static final PropertyBool POWERED = PropertyBool.create("powered");

	public GearshiftBlock() {
		super(Material.WOOD, SoundType.WOOD);
		setHarvestLevel("axe", 0);
		setDefaultState(getDefaultState().withProperty(POWERED, false));
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, AXIS, POWERED);
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(AXIS).ordinal() | (state.getValue(POWERED) ? 4 : 0);
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		EnumFacing.Axis[] axes = EnumFacing.Axis.values();
		return getDefaultState().withProperty(AXIS, axes[(meta & 3) % axes.length]).withProperty(POWERED, (meta & 4) != 0);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new GearshiftTileEntity();
	}

	@Override
	public boolean hasStaticModel() {
		return true;
	}

	@Override
	public EnumFacing[] getShaftHalfFacings(IBlockState state) {
		EnumFacing.Axis axis = state.getValue(AXIS);
		return new EnumFacing[] { net.create12.util.AxisUtil.positive(axis),
			net.create12.util.AxisUtil.positive(axis).getOpposite() };
	}

	@Override
	public boolean hasShaftTowards(IBlockAccess world, BlockPos pos, IBlockState state, EnumFacing face) {
		return face.getAxis() == state.getValue(AXIS);
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY,
		float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
		return super.getStateForPlacement(world, pos, facing, hitX, hitY, hitZ, meta, placer, hand)
			.withProperty(POWERED, world.isBlockPowered(pos));
	}

	@Override
	public boolean areStatesKineticallyEquivalent(IBlockState oldState, IBlockState newState) {
		return super.areStatesKineticallyEquivalent(oldState, newState)
			&& oldState.getValue(POWERED) == newState.getValue(POWERED);
	}

	@Override
	public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
		if (world.isRemote)
			return;

		boolean previouslyPowered = state.getValue(POWERED);
		if (previouslyPowered != world.isBlockPowered(pos)) {
			detachKinetics(world, pos, true);
			world.setBlockState(pos, state.cycleProperty(POWERED), 2);
		}
	}

	/** Отсоединяет блок от сети; при необходимости подключает заново на следующем тике. */
	public static void detachKinetics(World world, BlockPos pos, boolean reAttachNextTick) {
		TileEntity te = world.getTileEntity(pos);
		if (!(te instanceof KineticTileEntity))
			return;
		((KineticTileEntity) te).detachKinetics();

		if (reAttachNextTick) {
			final BlockPos target = pos.toImmutable();
			TickScheduler.runNextTick(() -> {
				TileEntity again = world.getTileEntity(target);
				if (again instanceof KineticTileEntity)
					RotationPropagator.handleAdded(world, target, (KineticTileEntity) again);
			});
		}
	}
}

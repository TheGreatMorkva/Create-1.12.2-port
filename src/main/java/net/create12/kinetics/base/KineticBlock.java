package net.create12.kinetics.base;

import java.util.List;

import net.create12.CreateTab;
import net.create12.util.TickScheduler;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Базовый блок кинетической сети.
 */
public abstract class KineticBlock extends BlockContainer implements IRotate, IWrenchable {

	protected KineticBlock(Material material, SoundType sound) {
		super(material);
		setCreativeTab(CreateTab.INSTANCE);
		setSoundType(sound);
		setHardness(3.2f);
		setResistance(6f);
	}

	// -------------------------------------------------------------- render

	/** Если true, сам блок рисуется чанком (статичная часть), а TESR добавляет только вращающуюся деталь. */
	public boolean hasStaticModel() {
		return false;
	}

	private static final EnumFacing[] NO_FACINGS = new EnumFacing[0];

	/**
	 * Стороны, в которые торчат вращающиеся валы-половинки (модель shaft_half), рисуемые TESR.
	 * Используется блоками со статичной моделью: мотор, коробка передач, муфта.
	 */
	public EnumFacing[] getShaftHalfFacings(IBlockState state) {
		return NO_FACINGS;
	}

	@Override
	public EnumBlockRenderType getRenderType(IBlockState state) {
		return hasStaticModel() ? EnumBlockRenderType.MODEL : EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state) {
		return false;
	}

	@Override
	public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
		return BlockFaceShape.UNDEFINED;
	}

	// ------------------------------------------------------------- kinetic

	public boolean areStatesKineticallyEquivalent(IBlockState oldState, IBlockState newState) {
		return oldState.getBlock() == newState.getBlock()
			&& getRotationAxis(oldState) == getRotationAxis(newState);
	}

	/** Возвращает состояние блока, повёрнутое вокруг оси грани, либо null, если повернуть нельзя. */
	protected IBlockState getRotatedBlockState(IBlockState state, EnumFacing face) {
		return null;
	}

	@Override
	public EnumActionResult onWrenched(IBlockState state, World world, BlockPos pos, EnumFacing face,
		EntityPlayer player) {
		IBlockState rotated = getRotatedBlockState(state, face);
		if (rotated == null || rotated == state)
			return EnumActionResult.PASS;
		if (!world.isRemote)
			switchToBlockState(world, pos, rotated);
		return EnumActionResult.SUCCESS;
	}

	/** Меняет состояние блока, корректно пересобирая кинетическую сеть. */
	public static void switchToBlockState(World world, BlockPos pos, IBlockState state) {
		if (world.isRemote)
			return;

		TileEntity te = world.getTileEntity(pos);
		IBlockState current = world.getBlockState(pos);
		if (current == state)
			return;

		if (te instanceof KineticTileEntity && state.getBlock() instanceof KineticBlock
			&& !((KineticBlock) state.getBlock()).areStatesKineticallyEquivalent(current, state)) {
			KineticTileEntity kte = (KineticTileEntity) te;
			if (kte.hasNetwork()) {
				KineticNetwork net = kte.getOrCreateNetwork();
				if (net != null)
					net.remove(kte);
			}
			kte.detachKinetics();
			kte.removeSource();
		}

		world.setBlockState(pos, state, 3);

		TileEntity after = world.getTileEntity(pos);
		if (after instanceof KineticTileEntity)
			((KineticTileEntity) after).updateSpeed = true;
	}

	@Override
	public void breakBlock(World world, BlockPos pos, IBlockState state) {
		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(pos);
			if (te instanceof KineticTileEntity) {
				KineticTileEntity kte = (KineticTileEntity) te;
				final float speed = kte.getTheoreticalSpeed();
				final List<BlockPos> neighbours = RotationPropagator.getPotentialNeighbourLocations(kte);
				final BlockPos removedPos = pos.toImmutable();
				if (kte.hasNetwork()) {
					KineticNetwork net = kte.getOrCreateNetwork();
					if (net != null)
						net.remove(kte);
				}
				// блок ещё стоит в мире; пересчитываем соседей уже после его удаления
				TickScheduler.runNextTick(() -> RotationPropagator.handleRemoved(world, removedPos, speed, neighbours));
			}
		}
		super.breakBlock(world, pos, state);
	}
}

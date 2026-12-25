package net.create12.kinetics.base;

import java.util.LinkedList;
import java.util.List;

import net.create12.config.CreateConfig;
import net.create12.util.AxisUtil;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing.Axis;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Распространение вращения между соседними кинетическими блоками:
 * определяет, какие блоки связаны, во сколько раз меняется скорость, и обновляет источники.
 */
public class RotationPropagator {

	private static final int MAX_FLICKER_SCORE = 128;

	/**
	 * Изменение скорости при передаче между двумя блоками: ось-ось даёт 1, шестерня 1:1 разворачивает вращение (-1),
	 * большая-малая даёт -2 или -0.5. Ноль означает отсутствие связи.
	 */
	private static float getRotationSpeedModifier(KineticTileEntity from, KineticTileEntity to) {
		final IBlockState stateFrom = from.getBlockState();
		final IBlockState stateTo = to.getBlockState();

		Block fromBlock = stateFrom.getBlock();
		Block toBlock = stateTo.getBlock();
		if (!(fromBlock instanceof IRotate && toBlock instanceof IRotate))
			return 0;

		final IRotate definitionFrom = (IRotate) fromBlock;
		final IRotate definitionTo = (IRotate) toBlock;
		final BlockPos diff = to.getPos().subtract(from.getPos());
		final EnumFacing direction = AxisUtil.nearest(diff);
		final World world = from.getWorld();

		boolean alignedAxes = true;
		for (Axis axis : Axis.values())
			if (axis != direction.getAxis())
				if (AxisUtil.choose(axis, diff) != 0)
					alignedAxes = false;

		boolean connectedByAxis = alignedAxes && definitionFrom.hasShaftTowards(world, from.getPos(), stateFrom, direction)
			&& definitionTo.hasShaftTowards(world, to.getPos(), stateTo, direction.getOpposite());

		boolean connectedByGears = ICogWheel.isSmallCog(stateFrom) && ICogWheel.isSmallCog(stateTo);

		float custom = from.propagateRotationTo(to, stateFrom, stateTo, diff, connectedByAxis, connectedByGears);
		if (custom != 0)
			return custom;

		// ось <-> ось
		if (connectedByAxis) {
			float axisModifier = to.getAxisSpeedModifier(direction.getOpposite());
			if (axisModifier != 0)
				axisModifier = 1 / axisModifier;
			return from.getAxisSpeedModifier(direction) * axisModifier;
		}

		// большая <-> большая
		if (isLargeToLargeGear(stateFrom, stateTo, diff)) {
			Axis sourceAxis = definitionFrom.getRotationAxis(stateFrom);
			Axis targetAxis = definitionTo.getRotationAxis(stateTo);
			int sourceAxisDiff = AxisUtil.choose(sourceAxis, diff);
			int targetAxisDiff = AxisUtil.choose(targetAxis, diff);

			return sourceAxisDiff > 0 ^ targetAxisDiff > 0 ? -1 : 1;
		}

		// малая <-> большая
		if (ICogWheel.isLargeCog(stateFrom) && ICogWheel.isSmallCog(stateTo))
			if (isLargeToSmallCog(stateFrom, stateTo, definitionFrom, definitionTo, diff))
				return -2f;
		if (ICogWheel.isLargeCog(stateTo) && ICogWheel.isSmallCog(stateFrom))
			if (isLargeToSmallCog(stateTo, stateFrom, definitionTo, definitionFrom, diff))
				return -.5f;

		// малая <-> малая
		if (connectedByGears) {
			if (AxisUtil.manhattan(diff) != 1)
				return 0;
			if (ICogWheel.isLargeCog(stateTo))
				return 0;
			if (direction.getAxis() == definitionFrom.getRotationAxis(stateFrom))
				return 0;
			if (definitionFrom.getRotationAxis(stateFrom) == definitionTo.getRotationAxis(stateTo))
				return -1;
		}

		return 0;
	}

	private static float getConveyedSpeed(KineticTileEntity from, KineticTileEntity to) {
		float rotationSpeedModifier = getRotationSpeedModifier(from, to);
		return from.getTheoreticalSpeed() * rotationSpeedModifier;
	}

	private static boolean isLargeToLargeGear(IBlockState from, IBlockState to, BlockPos diff) {
		if (!ICogWheel.isLargeCog(from) || !ICogWheel.isLargeCog(to))
			return false;
		Axis fromAxis = ((IRotate) from.getBlock()).getRotationAxis(from);
		Axis toAxis = ((IRotate) to.getBlock()).getRotationAxis(to);
		if (fromAxis == toAxis)
			return false;
		for (Axis axis : Axis.values()) {
			int axisDiff = AxisUtil.choose(axis, diff);
			if (axis == fromAxis || axis == toAxis) {
				if (axisDiff == 0)
					return false;

			} else if (axisDiff != 0)
				return false;
		}
		return true;
	}

	private static boolean isLargeToSmallCog(IBlockState from, IBlockState to, IRotate defFrom, IRotate defTo,
		BlockPos diff) {
		Axis axisFrom = defFrom.getRotationAxis(from);
		if (axisFrom != defTo.getRotationAxis(to))
			return false;
		if (AxisUtil.choose(axisFrom, diff) != 0)
			return false;
		for (Axis axis : Axis.values()) {
			if (axis == axisFrom)
				continue;
			if (Math.abs(AxisUtil.choose(axis, diff)) != 1)
				return false;
		}
		return true;
	}

	/**
	 * Вставляет добавленную позицию в кинетическую сеть.
	 */
	public static void handleAdded(World world, BlockPos pos, KineticTileEntity addedTe) {
		if (world.isRemote)
			return;
		if (!world.isBlockLoaded(pos))
			return;
		propagateNewSource(addedTe);
	}

	/**
	 * Ищет сети без источника рядом с данным блоком и обновляет их.
	 */
	private static void propagateNewSource(KineticTileEntity currentTe) {
		BlockPos pos = currentTe.getPos();
		World world = currentTe.getWorld();

		for (KineticTileEntity neighbourTe : getConnectedNeighbours(currentTe)) {
			float speedOfCurrent = currentTe.getTheoreticalSpeed();
			float speedOfNeighbour = neighbourTe.getTheoreticalSpeed();
			float newSpeed = getConveyedSpeed(currentTe, neighbourTe);
			float oppositeSpeed = getConveyedSpeed(neighbourTe, currentTe);

			if (newSpeed == 0 && oppositeSpeed == 0)
				continue;

			boolean incompatible =
				Math.signum(newSpeed) != Math.signum(speedOfNeighbour) && (newSpeed != 0 && speedOfNeighbour != 0);

			boolean tooFast = Math.abs(newSpeed) > CreateConfig.maxRotationSpeed
				|| Math.abs(oppositeSpeed) > CreateConfig.maxRotationSpeed;

			boolean speedChangedTooOften = currentTe.getFlickerScore() > MAX_FLICKER_SCORE;
			if (tooFast || speedChangedTooOften) {
				world.destroyBlock(pos, true);
				return;
			}

			// противоположные направления: ломаем блок
			if (incompatible) {
				world.destroyBlock(pos, true);
				return;

				// одно направление: более быстрая сеть подавляет медленную
			} else {

				// сосед быстрее: подчиняем входящее дерево
				if (Math.abs(oppositeSpeed) > Math.abs(speedOfCurrent)) {
					float prevSpeed = currentTe.getSpeed();
					currentTe.setSource(neighbourTe.getPos());
					currentTe.setSpeed(getConveyedSpeed(neighbourTe, currentTe));
					currentTe.onSpeedChanged(prevSpeed);
					currentTe.sendData();

					propagateNewSource(currentTe);
					return;
				}

				// текущий быстрее: подчиняем дерево соседа
				if (Math.abs(newSpeed) >= Math.abs(speedOfNeighbour)) {

					// цикл в собственной сети подавлять нельзя
					if (!currentTe.hasNetwork() || currentTe.network.equals(neighbourTe.network)) {
						float epsilon = Math.abs(speedOfNeighbour) / 256f / 256f;
						if (Math.abs(newSpeed) > Math.abs(speedOfNeighbour) + epsilon)
							world.destroyBlock(pos, true);
						continue;
					}

					if (currentTe.hasSource() && currentTe.source.equals(neighbourTe.getPos()))
						currentTe.removeSource();

					float prevSpeed = neighbourTe.getSpeed();
					neighbourTe.setSource(currentTe.getPos());
					neighbourTe.setSpeed(getConveyedSpeed(currentTe, neighbourTe));
					neighbourTe.onSpeedChanged(prevSpeed);
					neighbourTe.sendData();
					propagateNewSource(neighbourTe);
					continue;
				}
			}

			if (neighbourTe.getTheoreticalSpeed() == newSpeed)
				continue;

			float prevSpeed = neighbourTe.getSpeed();
			neighbourTe.setSpeed(newSpeed);
			neighbourTe.setSource(currentTe.getPos());
			neighbourTe.onSpeedChanged(prevSpeed);
			neighbourTe.sendData();
			propagateNewSource(neighbourTe);
		}
	}

	/**
	 * Убирает блок из сети: все соседи, чьим источником он был, пересчитываются.
	 *
	 * @param removedSpeed скорость удаляемого блока
	 * @param neighbourLocations возможные позиции соседей, собранные до удаления блока
	 */
	public static void handleRemoved(World world, BlockPos pos, float removedSpeed, List<BlockPos> neighbourLocations) {
		if (world.isRemote)
			return;
		if (removedSpeed == 0)
			return;

		for (BlockPos neighbourPos : neighbourLocations) {
			if (!world.isBlockLoaded(neighbourPos))
				continue;
			IBlockState neighbourState = world.getBlockState(neighbourPos);
			if (!(neighbourState.getBlock() instanceof IRotate))
				continue;
			TileEntity te = world.getTileEntity(neighbourPos);
			if (!(te instanceof KineticTileEntity))
				continue;

			final KineticTileEntity neighbourTe = (KineticTileEntity) te;
			if (!neighbourTe.hasSource() || !neighbourTe.source.equals(pos))
				continue;

			propagateMissingSource(neighbourTe);
		}
	}

	/**
	 * Сбрасывает всю подсеть, зависящую от данного блока, и ищет новый источник.
	 */
	private static void propagateMissingSource(KineticTileEntity updateTe) {
		final World world = updateTe.getWorld();

		List<KineticTileEntity> potentialNewSources = new LinkedList<>();
		List<BlockPos> frontier = new LinkedList<>();
		frontier.add(updateTe.getPos());
		BlockPos missingSource = updateTe.hasSource() ? updateTe.source : null;

		while (!frontier.isEmpty()) {
			final BlockPos pos = frontier.remove(0);
			TileEntity te = world.getTileEntity(pos);
			if (!(te instanceof KineticTileEntity))
				continue;
			final KineticTileEntity currentTe = (KineticTileEntity) te;

			currentTe.removeSource();
			currentTe.sendData();

			for (KineticTileEntity neighbourTe : getConnectedNeighbours(currentTe)) {
				if (neighbourTe.getPos().equals(missingSource))
					continue;
				if (!neighbourTe.hasSource())
					continue;

				if (!neighbourTe.source.equals(pos)) {
					potentialNewSources.add(neighbourTe);
					continue;
				}

				if (neighbourTe.isSource())
					potentialNewSources.add(neighbourTe);

				frontier.add(neighbourTe.getPos());
			}
		}

		for (KineticTileEntity newSource : potentialNewSources) {
			if (newSource.hasSource() || newSource.isSource()) {
				propagateNewSource(newSource);
				return;
			}
		}
	}

	private static KineticTileEntity findConnectedNeighbour(KineticTileEntity currentTe, BlockPos neighbourPos) {
		World world = currentTe.getWorld();
		if (!world.isBlockLoaded(neighbourPos))
			return null;
		IBlockState neighbourState = world.getBlockState(neighbourPos);
		if (!(neighbourState.getBlock() instanceof IRotate))
			return null;
		if (!neighbourState.getBlock().hasTileEntity(neighbourState))
			return null;
		TileEntity neighbourTe = world.getTileEntity(neighbourPos);
		if (!(neighbourTe instanceof KineticTileEntity))
			return null;
		KineticTileEntity neighbourKte = (KineticTileEntity) neighbourTe;
		if (!isConnected(currentTe, neighbourKte) && !isConnected(neighbourKte, currentTe))
			return null;
		return neighbourKte;
	}

	public static boolean isConnected(KineticTileEntity from, KineticTileEntity to) {
		final IBlockState stateFrom = from.getBlockState();
		final IBlockState stateTo = to.getBlockState();
		return getRotationSpeedModifier(from, to) != 0 || from.isCustomConnection(to, stateFrom, stateTo);
	}

	private static List<KineticTileEntity> getConnectedNeighbours(KineticTileEntity te) {
		List<KineticTileEntity> neighbours = new LinkedList<>();
		for (BlockPos neighbourPos : getPotentialNeighbourLocations(te)) {
			final KineticTileEntity neighbourTe = findConnectedNeighbour(te, neighbourPos);
			if (neighbourTe == null)
				continue;

			neighbours.add(neighbourTe);
		}
		return neighbours;
	}

	public static List<BlockPos> getPotentialNeighbourLocations(KineticTileEntity te) {
		List<BlockPos> neighbours = new LinkedList<>();
		BlockPos blockPos = te.getPos();
		World world = te.getWorld();

		if (!world.isBlockLoaded(blockPos))
			return neighbours;

		for (EnumFacing facing : AxisUtil.DIRECTIONS) {
			BlockPos relative = blockPos.offset(facing);
			if (world.isBlockLoaded(relative))
				neighbours.add(relative);
		}

		IBlockState blockState = te.getBlockState();
		if (!(blockState.getBlock() instanceof IRotate))
			return neighbours;
		IRotate block = (IRotate) blockState.getBlock();
		return te.addPropagationLocations(block, blockState, neighbours);
	}
}

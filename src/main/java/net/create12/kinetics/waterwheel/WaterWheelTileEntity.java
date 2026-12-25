package net.create12.kinetics.waterwheel;

import java.util.ArrayList;
import java.util.List;

import net.create12.kinetics.base.GeneratingKineticTileEntity;
import net.create12.util.AxisUtil;
import net.create12.util.FluidFlow;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing.Axis;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Водяное колесо: вращается течением воды (или лавы) в соседних блоках в плоскости колеса.
 */
public class WaterWheelTileEntity extends GeneratingKineticTileEntity {

	public int flowScore;
	private int scanCountdown;

	protected int getSize() {
		return 1;
	}

	protected Axis getAxis() {
		IBlockState state = world.getBlockState(pos);
		if (state.getBlock() instanceof WaterWheelBlock)
			return ((WaterWheelBlock) state.getBlock()).getRotationAxis(state);
		return Axis.X;
	}

	/** Смещения блоков, течение в которых вращает колесо. */
	protected List<BlockPos> getOffsetsToCheck() {
		Axis axis = getAxis();
		List<BlockPos> offsets = new ArrayList<>();
		for (EnumFacing d : EnumFacing.values())
			if (d.getAxis() != axis)
				offsets.add(new BlockPos(d.getFrontOffsetX(), d.getFrontOffsetY(), d.getFrontOffsetZ()));
		return offsets;
	}

	@Override
	protected void initialize() {
		if (world != null && !world.isRemote)
			flowScore = computeFlowScore();
		super.initialize();
	}

	@Override
	public void update() {
		super.update();
		if (world == null || world.isRemote)
			return;
		// вода может менять направление течения без оповещения соседей, поэтому проверяем периодически
		if (scanCountdown-- <= 0) {
			scanCountdown = 20;
			determineAndApplyFlowScore();
		}
	}

	public void determineAndApplyFlowScore() {
		setFlowScoreAndUpdate(computeFlowScore());
	}

	private int computeFlowScore() {
		Axis axis = getAxis();
		int score = 0;

		for (BlockPos offset : getOffsetsToCheck()) {
			BlockPos target = pos.add(offset.getX(), offset.getY(), offset.getZ());
			Vec3d flow = FluidFlow.getFlow(world, target);
			// учитываем только течение в плоскости колеса
			flow = new Vec3d(axis == Axis.X ? 0 : flow.x, axis == Axis.Y ? 0 : flow.y, axis == Axis.Z ? 0 : flow.z);
			if (flow.lengthSquared() == 0)
				continue;

			flow = flow.normalize();
			Vec3d normal = new Vec3d(offset.getX(), offset.getY(), offset.getZ()).normalize();
			Vec3d positiveMotion = FluidFlow.rotate90(normal, axis);
			double dot = flow.dotProduct(positiveMotion);
			if (Math.abs(dot) > .5)
				score += Math.signum(dot);
		}
		return score;
	}

	public void setFlowScoreAndUpdate(int score) {
		if (flowScore == score)
			return;
		flowScore = score;
		updateGeneratedRotation();
		markDirty();
	}

	@Override
	public float getGeneratedSpeed() {
		return Math.max(-1, Math.min(1, flowScore)) * 8f / getSize();
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		compound = super.writeToNBT(compound);
		compound.setInteger("FlowScore", flowScore);
		return compound;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		flowScore = compound.getInteger("FlowScore");
	}
}

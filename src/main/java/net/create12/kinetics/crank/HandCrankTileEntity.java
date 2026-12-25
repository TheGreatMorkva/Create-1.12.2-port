package net.create12.kinetics.crank;

import net.create12.kinetics.base.GeneratingKineticTileEntity;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;

public class HandCrankTileEntity extends GeneratingKineticTileEntity {

	public int inUse;
	public boolean backwards;
	public float independentAngle;
	public float chasingVelocity;

	public void turn(boolean back) {
		boolean update = false;

		if (getGeneratedSpeed() == 0 || back != backwards)
			update = true;

		inUse = 10;
		this.backwards = back;
		if (update && world != null && !world.isRemote)
			updateGeneratedRotation();
	}

	/** Угол ручки в «оборотах» оригинала (значение делится на 360). */
	public float getIndependentAngle(float partialTicks) {
		return (independentAngle + partialTicks * chasingVelocity) / 360;
	}

	@Override
	public float getGeneratedSpeed() {
		Block block = getBlockType();
		if (!(block instanceof HandCrankBlock))
			return 0;
		HandCrankBlock crank = (HandCrankBlock) block;
		int speed = (inUse == 0 ? 0 : backwards ? -1 : 1) * crank.getRotationSpeed();
		return convertToDirection(speed, getBlockState().getValue(HandCrankBlock.FACING));
	}

	public static float convertToDirection(float axisSpeed, net.minecraft.util.EnumFacing d) {
		return d.getAxisDirection() == net.minecraft.util.EnumFacing.AxisDirection.POSITIVE ? axisSpeed : -axisSpeed;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		compound = super.writeToNBT(compound);
		compound.setInteger("InUse", inUse);
		compound.setBoolean("Backwards", backwards);
		return compound;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		inUse = compound.getInteger("InUse");
		backwards = compound.getBoolean("Backwards");
	}

	@Override
	public void update() {
		super.update();

		float actualSpeed = getSpeed();
		chasingVelocity += ((actualSpeed * 10 / 3f) - chasingVelocity) * .25f;
		independentAngle += chasingVelocity;

		if (inUse > 0) {
			inUse--;

			if (inUse == 0 && world != null && !world.isRemote)
				updateGeneratedRotation();
		}
	}
}

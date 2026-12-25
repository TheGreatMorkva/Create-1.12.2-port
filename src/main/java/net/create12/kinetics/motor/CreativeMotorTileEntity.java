package net.create12.kinetics.motor;

import net.create12.config.CreateConfig;
import net.create12.kinetics.base.GeneratingKineticTileEntity;
import net.minecraft.nbt.NBTTagCompound;

public class CreativeMotorTileEntity extends GeneratingKineticTileEntity {

	public static final int MAX_SPEED = 256;

	/** Заданная скорость со знаком (знак = направление вращения). */
	private int generatedSpeed = CreateConfig.creativeMotorDefaultSpeed;

	@Override
	public float getGeneratedSpeed() {
		return generatedSpeed;
	}

	public int getConfiguredSpeed() {
		return generatedSpeed;
	}

	public void setConfiguredSpeed(int speed) {
		speed = Math.max(-MAX_SPEED, Math.min(MAX_SPEED, speed));
		if (speed == 0)
			speed = 1;
		if (speed == generatedSpeed)
			return;
		generatedSpeed = speed;
		markDirty();
		if (world != null && !world.isRemote)
			updateGeneratedRotation();
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		compound = super.writeToNBT(compound);
		compound.setInteger("GeneratedSpeed", generatedSpeed);
		return compound;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("GeneratedSpeed"))
			generatedSpeed = compound.getInteger("GeneratedSpeed");
	}
}

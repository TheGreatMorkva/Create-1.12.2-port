package net.create12.kinetics.transmission;

import net.create12.kinetics.base.DirectionalShaftHalvesTileEntity;
import net.minecraft.util.EnumFacing;

/**
 * Блок с двумя валами на одной оси, скорости которых могут различаться (муфта, gearshift).
 */
public abstract class SplitShaftTileEntity extends DirectionalShaftHalvesTileEntity {

	public abstract float getRotationSpeedModifier(EnumFacing face);

	@Override
	protected float computeAxisSpeedModifier(EnumFacing direction) {
		return getRotationSpeedModifier(direction);
	}
}

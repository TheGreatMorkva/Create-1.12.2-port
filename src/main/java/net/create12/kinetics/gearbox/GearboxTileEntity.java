package net.create12.kinetics.gearbox;

import net.create12.kinetics.base.DirectionalShaftHalvesTileEntity;
import net.minecraft.util.EnumFacing;

public class GearboxTileEntity extends DirectionalShaftHalvesTileEntity {

	@Override
	protected float computeAxisSpeedModifier(EnumFacing direction) {
		EnumFacing sourceFacing = getSourceFacing();
		if (sourceFacing == null)
			return 1;
		if (direction.getAxis() == sourceFacing.getAxis())
			return direction == sourceFacing ? 1 : -1;
		return direction.getAxisDirection() == sourceFacing.getAxisDirection() ? -1 : 1;
	}
}

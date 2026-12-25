package net.create12.kinetics.transmission;

import net.minecraft.util.EnumFacing;

public class GearshiftTileEntity extends SplitShaftTileEntity {

	@Override
	public float getRotationSpeedModifier(EnumFacing face) {
		if (hasSource()) {
			if (face != getSourceFacing() && getBlockState().getValue(GearshiftBlock.POWERED))
				return -1;
		}
		return 1;
	}
}

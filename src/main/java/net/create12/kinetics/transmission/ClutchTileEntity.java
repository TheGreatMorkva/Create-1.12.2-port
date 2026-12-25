package net.create12.kinetics.transmission;

import net.minecraft.util.EnumFacing;

public class ClutchTileEntity extends SplitShaftTileEntity {

	@Override
	public float getRotationSpeedModifier(EnumFacing face) {
		if (hasSource()) {
			if (face != getSourceFacing() && getBlockState().getValue(GearshiftBlock.POWERED))
				return 0;
		}
		return 1;
	}
}

package net.create12.kinetics.base;

import net.create12.util.AxisUtil;
import net.minecraft.util.EnumFacing;

/**
 * Блок с несколькими независимыми валами-половинками (коробка передач, муфта): направление вращения
 * каждой половинки зависит от стороны, с которой пришло вращение.
 */
public class DirectionalShaftHalvesTileEntity extends KineticTileEntity {

	/** Сторона, откуда пришло вращение, либо null, если источника нет. */
	public EnumFacing getSourceFacing() {
		if (source == null)
			return null;
		return AxisUtil.nearest(source.subtract(pos));
	}

	@Override
	public float getAxisSpeedModifier(EnumFacing direction) {
		if (!(hasSource() || isSource()))
			return 1;
		return computeAxisSpeedModifier(direction);
	}

	protected float computeAxisSpeedModifier(EnumFacing direction) {
		return 1;
	}
}

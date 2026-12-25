package net.create12.client;

import net.create12.kinetics.base.KineticTileEntity;
import net.create12.kinetics.waterwheel.WaterWheelBlock;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;

/**
 * Водяное колесо: ступицу рисует чанк, колесо (OBJ) вращается вместе с сетью.
 */
public class WaterWheelRenderer extends KineticRenderer {

	@Override
	public void render(KineticTileEntity te, double x, double y, double z, float partialTicks, int destroyStage,
		float alpha) {
		if (te.getWorld() == null)
			return;
		IBlockState state = te.getWorld().getBlockState(te.getPos());
		if (!(state.getBlock() instanceof WaterWheelBlock))
			return;

		EnumFacing facing = state.getValue(WaterWheelBlock.FACING);
		float angle = (AnimationTicks.getRenderTime() * te.getSpeed() * 3f / 10) % 360;
		drawObj(te, ObjModels.waterWheel(), x, y, z, facing.getAxis(), angle, facing);
	}
}

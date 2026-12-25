package net.create12.client;

import net.create12.kinetics.base.KineticTileEntity;
import net.create12.kinetics.crank.HandCrankBlock;
import net.create12.kinetics.crank.HandCrankTileEntity;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.util.EnumFacing;

/**
 * Ручной привод: вал вращается вместе с сетью, ручка крутится независимо (быстро, пока игрок крутит).
 */
public class HandCrankRenderer extends KineticRenderer {

	public static final ModelResourceLocation HANDLE = new ModelResourceLocation("create:hand_crank_handle", "inventory");

	@Override
	public void render(KineticTileEntity te, double x, double y, double z, float partialTicks, int destroyStage,
		float alpha) {
		super.render(te, x, y, z, partialTicks, destroyStage, alpha);

		if (te.getWorld() == null || !(te instanceof HandCrankTileEntity))
			return;
		IBlockState state = te.getWorld().getBlockState(te.getPos());
		if (!(state.getBlock() instanceof HandCrankBlock))
			return;

		EnumFacing facing = state.getValue(HandCrankBlock.FACING);
		IBakedModel handle = getPartial(HANDLE);
		float angle = (float) Math.toDegrees(((HandCrankTileEntity) te).getIndependentAngle(partialTicks));
		draw(te, handle, state, x, y, z, facing.getAxis(), angle % 360, facing.getOpposite());
	}
}

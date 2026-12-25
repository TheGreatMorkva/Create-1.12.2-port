package net.create12.client;

import net.create12.kinetics.base.ICogWheel;
import net.create12.kinetics.base.KineticBlock;
import net.create12.kinetics.base.KineticTileEntity;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing.Axis;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * Рисует вращающиеся детали кинетических блоков.
 * Блок без статичной модели: вращается модель самого состояния блока вокруг оси.
 * Блок со статичной моделью: чанк рисует корпус, а TESR добавляет валы-половинки (shaft_half) по сторонам.
 */
public class KineticRenderer extends TileEntitySpecialRenderer<KineticTileEntity> {

	public static final ModelResourceLocation SHAFT_HALF = new ModelResourceLocation("create:shaft_half", "inventory");

	@Override
	public void render(KineticTileEntity te, double x, double y, double z, float partialTicks, int destroyStage,
		float alpha) {
		World world = te.getWorld();
		if (world == null)
			return;
		BlockPos pos = te.getPos();
		IBlockState state = world.getBlockState(pos);
		if (!(state.getBlock() instanceof KineticBlock))
			return;
		KineticBlock block = (KineticBlock) state.getBlock();

		EnumFacing[] halves = block.getShaftHalfFacings(state);
		if (halves.length > 0) {
			IBakedModel model = getPartial(SHAFT_HALF);
			for (EnumFacing facing : halves) {
				Axis axis = facing.getAxis();
				float modifier = te.getAxisSpeedModifier(facing);
				float offset = getRotationOffsetForPosition(te, pos, axis, state);
				float angle = ((AnimationTicks.getRenderTime() * te.getSpeed() * 3f / 10) % 360) * modifier + offset;
				draw(te, model, state, x, y, z, axis, angle % 360, facing);
			}
			return;
		}

		if (block.hasStaticModel())
			return;

		Axis axis = block.getRotationAxis(state);
		IBakedModel model = Minecraft.getMinecraft().getBlockRendererDispatcher().getModelForState(state);
		draw(te, model, state, x, y, z, axis, getAngle(te, pos, axis, state), null);
	}

	protected static IBakedModel getPartial(ModelResourceLocation location) {
		return Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getModelManager().getModel(location);
	}

	/**
	 * Рисует модель с поворотом angle (градусы) вокруг оси spinAxis, проходящей через центр блока.
	 * Если orient не null, модель (заданная смотрящей на юг) сперва разворачивается в эту сторону.
	 */
	protected void draw(KineticTileEntity te, IBakedModel model, IBlockState state, double x, double y, double z,
		Axis spinAxis, float angle, EnumFacing orient) {
		World world = te.getWorld();
		BlockPos pos = te.getPos();
		BlockRendererDispatcher dispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();

		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		RenderHelper.disableStandardItemLighting();
		GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GlStateManager.enableBlend();
		GlStateManager.disableCull();
		if (Minecraft.isAmbientOcclusionEnabled())
			GlStateManager.shadeModel(GL11.GL_SMOOTH);
		else
			GlStateManager.shadeModel(GL11.GL_FLAT);

		GlStateManager.pushMatrix();
		GlStateManager.translate(x + .5, y + .5, z + .5);
		GlStateManager.rotate(angle, spinAxis == Axis.X ? 1 : 0, spinAxis == Axis.Y ? 1 : 0, spinAxis == Axis.Z ? 1 : 0);
		if (orient != null)
			orientFromSouth(orient);
		GlStateManager.translate(-.5, -.5, -.5);

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
		buffer.setTranslation(-pos.getX(), -pos.getY(), -pos.getZ());
		dispatcher.getBlockModelRenderer().renderModel(world, model, state, pos, buffer, false);
		buffer.setTranslation(0, 0, 0);
		tessellator.draw();

		GlStateManager.popMatrix();
		RenderHelper.enableStandardItemLighting();
	}

	/**
	 * Рисует OBJ-модель с поворотом angle (градусы) вокруг оси spinAxis; модель задана с осью вдоль Y
	 * и разворачивается так, чтобы её ось совпала с направлением axisFacing.
	 */
	protected void drawObj(KineticTileEntity te, ObjModel model, double x, double y, double z, Axis spinAxis,
		float angle, EnumFacing axisFacing) {
		World world = te.getWorld();
		BlockPos pos = te.getPos();
		int light = world.getCombinedLight(pos, 0);

		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		RenderHelper.disableStandardItemLighting();
		GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GlStateManager.enableBlend();
		GlStateManager.disableCull();

		GlStateManager.pushMatrix();
		GlStateManager.translate(x + .5, y + .5, z + .5);
		GlStateManager.rotate(angle, spinAxis == Axis.X ? 1 : 0, spinAxis == Axis.Y ? 1 : 0, spinAxis == Axis.Z ? 1 : 0);
		orientFromUp(axisFacing);
		GlStateManager.translate(-.5, -.5, -.5);

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
		model.render(buffer, (light >> 16) & 0xFFFF, light & 0xFFFF);
		tessellator.draw();

		GlStateManager.popMatrix();
		RenderHelper.enableStandardItemLighting();
	}

	/** Поворачивает модель, ось которой направлена вверх (+Y), в сторону facing. */
	protected static void orientFromUp(EnumFacing facing) {
		switch (facing) {
		case DOWN:
			GlStateManager.rotate(180, 1, 0, 0);
			break;
		case NORTH:
			GlStateManager.rotate(-90, 1, 0, 0);
			break;
		case SOUTH:
			GlStateManager.rotate(90, 1, 0, 0);
			break;
		case EAST:
			GlStateManager.rotate(-90, 0, 0, 1);
			break;
		case WEST:
			GlStateManager.rotate(90, 0, 0, 1);
			break;
		default:
			break;
		}
	}

	/** Поворачивает модель, заданную смотрящей на юг (+Z), в сторону facing. */
	protected static void orientFromSouth(EnumFacing facing) {
		switch (facing) {
		case NORTH:
			GlStateManager.rotate(180, 0, 1, 0);
			break;
		case EAST:
			GlStateManager.rotate(90, 0, 1, 0);
			break;
		case WEST:
			GlStateManager.rotate(-90, 0, 1, 0);
			break;
		case UP:
			GlStateManager.rotate(-90, 1, 0, 0);
			break;
		case DOWN:
			GlStateManager.rotate(90, 1, 0, 0);
			break;
		default:
			break;
		}
	}

	/** Угол в градусах; совпадает с формулой оригинала, чтобы шестерни зацеплялись зубьями. */
	public static float getAngle(KineticTileEntity te, BlockPos pos, Axis axis, IBlockState state) {
		float time = AnimationTicks.getRenderTime();
		float offset = getRotationOffsetForPosition(te, pos, axis, state);
		return (time * te.getSpeed() * 3f / 10 + offset) % 360;
	}

	public static float getRotationOffsetForPosition(KineticTileEntity te, BlockPos pos, Axis axis, IBlockState state) {
		float offset = ICogWheel.isLargeCog(state) ? 11.25f : 0;
		double d = (((axis == Axis.X) ? 0 : pos.getX()) + ((axis == Axis.Y) ? 0 : pos.getY())
			+ ((axis == Axis.Z) ? 0 : pos.getZ())) % 2;
		if (d == 0)
			offset = 22.5f;
		return offset + te.getRotationAngleOffset(axis);
	}
}

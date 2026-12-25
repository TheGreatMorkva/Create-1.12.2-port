package net.create12.client;

import java.util.HashMap;
import java.util.Map;

import net.create12.Create12;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Каталог OBJ-моделей мода: регистрирует их текстуры в блочном атласе и лениво загружает сами модели.
 */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = Create12.MODID)
public class ObjModels {

	public static final Map<String, String> WATER_WHEEL_MATERIALS = new HashMap<>();

	static {
		WATER_WHEEL_MATERIALS.put("axis", "create:block/axis");
		WATER_WHEEL_MATERIALS.put("axis_top", "create:block/axis_top");
		WATER_WHEEL_MATERIALS.put("waterwheel_metal", "create:block/waterwheel_metal");
		WATER_WHEEL_MATERIALS.put("waterwheel_log", "minecraft:blocks/log_spruce");
		WATER_WHEEL_MATERIALS.put("waterwheel_plank", "minecraft:blocks/planks_spruce");
	}

	private static ObjModel waterWheel;

	public static ObjModel waterWheel() {
		if (waterWheel == null)
			waterWheel = ObjModel.load(new ResourceLocation(Create12.MODID, "models/block/water_wheel/water_wheel.obj"),
				WATER_WHEEL_MATERIALS);
		return waterWheel;
	}

	@SubscribeEvent
	public static void onTextureStitch(TextureStitchEvent.Pre event) {
		if (event.getMap() != Minecraft.getMinecraft().getTextureMapBlocks())
			return;
		ObjModel.registerSprites(event.getMap(), WATER_WHEEL_MATERIALS);
	}
}

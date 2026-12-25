package net.create12.client;

import net.create12.Create12;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Клиентское время анимации (тики без паузы + частичный тик) для плавного вращения.
 */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = Create12.MODID)
public class AnimationTicks {

	private static int ticks;

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
		if (!Minecraft.getMinecraft().isGamePaused())
			ticks++;
	}

	public static float getRenderTime() {
		return ticks + Minecraft.getMinecraft().getRenderPartialTicks();
	}
}

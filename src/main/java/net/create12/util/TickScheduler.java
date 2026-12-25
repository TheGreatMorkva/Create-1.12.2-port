package net.create12.util;

import java.util.ArrayList;
import java.util.List;

import net.create12.Create12;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Выполняет отложенные задачи в конце следующего серверного тика.
 * Нужен, чтобы действовать уже после того, как блок реально заменён в мире.
 */
@Mod.EventBusSubscriber(modid = Create12.MODID)
public class TickScheduler {

	private static final List<Runnable> QUEUE = new ArrayList<>();

	public static void runNextTick(Runnable task) {
		synchronized (QUEUE) {
			QUEUE.add(task);
		}
	}

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
		List<Runnable> copy;
		synchronized (QUEUE) {
			if (QUEUE.isEmpty())
				return;
			copy = new ArrayList<>(QUEUE);
			QUEUE.clear();
		}
		for (Runnable task : copy) {
			try {
				task.run();
			} catch (RuntimeException e) {
				Create12.LOGGER.error("Ошибка в отложенной задаче", e);
			}
		}
	}
}

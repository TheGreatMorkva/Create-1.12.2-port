package net.create12.kinetics.base;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import net.create12.Create12;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Хранилище кинетических сетей по мирам.
 */
@Mod.EventBusSubscriber(modid = Create12.MODID)
public class TorquePropagator {

	private static final Map<World, Map<Long, KineticNetwork>> NETWORKS = new WeakHashMap<>();

	@SubscribeEvent
	public static void onWorldUnload(WorldEvent.Unload event) {
		NETWORKS.remove(event.getWorld());
	}

	public static KineticNetwork getOrCreateNetworkFor(KineticTileEntity te) {
		Long id = te.network;
		if (id == null)
			return null;
		Map<Long, KineticNetwork> map = NETWORKS.get(te.getWorld());
		if (map == null) {
			map = new HashMap<>();
			NETWORKS.put(te.getWorld(), map);
		}
		KineticNetwork network = map.get(id);
		if (network == null) {
			network = new KineticNetwork();
			network.id = id;
			map.put(id, network);
		}
		return network;
	}

	public static void removeNetwork(World world, Long id) {
		Map<Long, KineticNetwork> map = NETWORKS.get(world);
		if (map != null && id != null)
			map.remove(id);
	}
}

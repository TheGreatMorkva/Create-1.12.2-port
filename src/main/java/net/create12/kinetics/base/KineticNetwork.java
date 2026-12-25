package net.create12.kinetics.base;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Группа кинетических блоков с общим источником: суммирует ёмкость источников и нагрузку потребителей.
 */
public class KineticNetwork {

	public Long id;
	public boolean initialized;
	public Map<KineticTileEntity, Float> sources;
	public Map<KineticTileEntity, Float> members;

	private float currentCapacity;
	private float currentStress;
	private float unloadedCapacity;
	private float unloadedStress;
	private int unloadedMembers;

	public KineticNetwork() {
		sources = new HashMap<>();
		members = new HashMap<>();
	}

	public void initFromTE(float maxStress, float currentStress, int members) {
		unloadedCapacity = maxStress;
		unloadedStress = currentStress;
		unloadedMembers = members;
		initialized = true;
		updateStress();
		updateCapacity();
	}

	public void addSilently(KineticTileEntity te, float lastCapacity, float lastStress) {
		if (members.containsKey(te))
			return;
		if (te.isSource()) {
			unloadedCapacity -= lastCapacity * multiplier(te.getGeneratedSpeed());
			sources.put(te, te.calculateAddedStressCapacity());
		}

		unloadedStress -= lastStress * multiplier(te.getTheoreticalSpeed());
		members.put(te, te.calculateStressApplied());

		unloadedMembers--;
		if (unloadedMembers < 0)
			unloadedMembers = 0;
		if (unloadedCapacity < 0)
			unloadedCapacity = 0;
		if (unloadedStress < 0)
			unloadedStress = 0;
	}

	public void add(KineticTileEntity te) {
		if (members.containsKey(te))
			return;
		if (te.isSource())
			sources.put(te, te.calculateAddedStressCapacity());
		members.put(te, te.calculateStressApplied());
		updateFromNetwork(te);
		te.networkDirty = true;
	}

	public void updateCapacityFor(KineticTileEntity te, float capacity) {
		sources.put(te, capacity);
		updateCapacity();
	}

	public void updateStressFor(KineticTileEntity te, float stress) {
		members.put(te, stress);
		updateStress();
	}

	public void remove(KineticTileEntity te) {
		if (!members.containsKey(te))
			return;
		if (te.isSource())
			sources.remove(te);
		members.remove(te);
		te.updateFromNetwork(0, 0, 0);

		if (members.isEmpty()) {
			TorquePropagator.removeNetwork(te.getWorld(), id);
			return;
		}

		// один из оставшихся участников пересчитает сеть на своём тике
		for (KineticTileEntity member : members.keySet()) {
			member.networkDirty = true;
			break;
		}
	}

	public void sync() {
		for (KineticTileEntity te : members.keySet())
			updateFromNetwork(te);
	}

	private void updateFromNetwork(KineticTileEntity te) {
		te.updateFromNetwork(currentCapacity, currentStress, getSize());
	}

	public void updateCapacity() {
		float newMax = calculateCapacity();
		if (currentCapacity != newMax) {
			currentCapacity = newMax;
			sync();
		}
	}

	public void updateStress() {
		float newStress = calculateStress();
		if (currentStress != newStress) {
			currentStress = newStress;
			sync();
		}
	}

	public void updateNetwork() {
		float newStress = calculateStress();
		float newMax = calculateCapacity();
		if (currentStress != newStress || currentCapacity != newMax) {
			currentStress = newStress;
			currentCapacity = newMax;
			sync();
		}
	}

	public float calculateCapacity() {
		float present = 0;
		for (Iterator<KineticTileEntity> it = sources.keySet().iterator(); it.hasNext();) {
			KineticTileEntity te = it.next();
			if (te.getWorld() == null || te.getWorld().getTileEntity(te.getPos()) != te) {
				it.remove();
				continue;
			}
			present += getActualCapacityOf(te);
		}
		return present + unloadedCapacity;
	}

	public float calculateStress() {
		float present = 0;
		for (Iterator<KineticTileEntity> it = members.keySet().iterator(); it.hasNext();) {
			KineticTileEntity te = it.next();
			if (te.getWorld() == null || te.getWorld().getTileEntity(te.getPos()) != te) {
				it.remove();
				continue;
			}
			present += getActualStressOf(te);
		}
		return present + unloadedStress;
	}

	public float getActualCapacityOf(KineticTileEntity te) {
		return sources.get(te) * multiplier(te.getGeneratedSpeed());
	}

	public float getActualStressOf(KineticTileEntity te) {
		return members.get(te) * multiplier(te.getTheoreticalSpeed());
	}

	private static float multiplier(float speed) {
		return Math.abs(speed);
	}

	public int getSize() {
		return unloadedMembers + members.size();
	}
}

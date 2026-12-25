package net.create12.kinetics.base;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;

/**
 * Кинетический блок-источник (мотор, водяное колесо и т.д.).
 */
public class GeneratingKineticTileEntity extends KineticTileEntity {

	public boolean reActivateSource;

	@Override
	protected void initialize() {
		if (world != null && !world.isRemote && (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed()))
			updateGeneratedRotation();
		super.initialize();
	}

	protected void notifyStressCapacityChange(float capacity) {
		KineticNetwork net = getOrCreateNetwork();
		if (net != null)
			net.updateCapacityFor(this, capacity);
	}

	@Override
	public void removeSource() {
		if (hasSource() && isSource())
			reActivateSource = true;
		super.removeSource();
	}

	@Override
	public void setSource(BlockPos source) {
		super.setSource(source);
		TileEntity te = world.getTileEntity(source);
		if (!(te instanceof KineticTileEntity))
			return;
		KineticTileEntity sourceTe = (KineticTileEntity) te;
		if (reActivateSource && Math.abs(sourceTe.getSpeed()) >= Math.abs(getGeneratedSpeed()))
			reActivateSource = false;
	}

	@Override
	public void update() {
		super.update();
		if (world != null && !world.isRemote && reActivateSource) {
			updateGeneratedRotation();
			reActivateSource = false;
		}
	}

	public void updateGeneratedRotation() {
		float newSpeed = getGeneratedSpeed();
		float prevSpeed = this.speed;

		if (world == null || world.isRemote)
			return;

		if (prevSpeed != newSpeed)
			applyNewSpeed(prevSpeed, newSpeed);

		if (hasNetwork() && newSpeed != 0) {
			KineticNetwork net = getOrCreateNetwork();
			notifyStressCapacityChange(calculateAddedStressCapacity());
			net.updateStressFor(this, calculateStressApplied());
			net.updateStress();
		}

		onSpeedChanged(prevSpeed);
		sendData();
	}

	public void applyNewSpeed(float prevSpeed, float newSpeed) {

		// скорость стала 0
		if (newSpeed == 0) {
			if (hasSource()) {
				notifyStressCapacityChange(0);
				getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
				return;
			}
			detachKinetics();
			setSpeed(0);
			setNetwork(null);
			return;
		}

		// запуск: создаём новую сеть
		if (prevSpeed == 0) {
			setSpeed(newSpeed);
			setNetwork(createNetworkId());
			attachKinetics();
			return;
		}

		// скорость изменилась, а мы подчиняемся другому источнику
		if (hasSource()) {

			// остаёмся медленнее подчинителя
			if (Math.abs(prevSpeed) >= Math.abs(newSpeed)) {
				if (Math.signum(prevSpeed) != Math.signum(newSpeed))
					world.destroyBlock(pos, true);
				return;
			}

			// быстрее подключённой сети: становимся новым источником
			detachKinetics();
			setSpeed(newSpeed);
			source = null;
			setNetwork(createNetworkId());
			attachKinetics();
			return;
		}

		// переприменяем источник
		detachKinetics();
		setSpeed(newSpeed);
		attachKinetics();
	}

	public Long createNetworkId() {
		return pos.toLong();
	}
}

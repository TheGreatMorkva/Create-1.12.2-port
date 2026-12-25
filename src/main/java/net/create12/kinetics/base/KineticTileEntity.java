package net.create12.kinetics.base;

import java.util.List;

import net.create12.config.CreateConfig;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.create12.util.AxisUtil;

/**
 * Базовый TileEntity любого блока, вращающегося в кинетической сети.
 * Хранит скорость, источник, идентификатор сети и состояние перегрузки.
 */
public class KineticTileEntity extends TileEntity implements ITickable {

	public Long network;
	public BlockPos source;
	public boolean networkDirty;
	public boolean updateSpeed;

	protected float speed;
	protected float capacity;
	protected float stress;
	protected boolean overStressed;

	private int flickerTally;
	private int networkSize;
	private int validationCountdown;
	protected float lastStressApplied;
	protected float lastCapacityProvided;
	private boolean firstTick = true;

	public KineticTileEntity() {
		updateSpeed = true;
	}

	// ---------------------------------------------------------------- tick

	protected void initialize() {
		if (hasNetwork() && !world.isRemote) {
			KineticNetwork net = getOrCreateNetwork();
			if (!net.initialized)
				net.initFromTE(capacity, stress, networkSize);
			net.addSilently(this, lastCapacityProvided, lastStressApplied);
		}
	}

	@Override
	public void update() {
		if (world == null)
			return;
		if (firstTick) {
			firstTick = false;
			initialize();
		}

		if (world.isRemote)
			return;

		if (needsSpeedUpdate())
			attachKinetics();

		if (validationCountdown-- <= 0) {
			validationCountdown = CreateConfig.kineticValidationFrequency;
			validateKinetics();
		}

		if (getFlickerScore() > 0)
			flickerTally = getFlickerScore() - 1;

		if (networkDirty) {
			if (hasNetwork())
				getOrCreateNetwork().updateNetwork();
			networkDirty = false;
		}
	}

	private void validateKinetics() {
		if (hasSource()) {
			if (!hasNetwork()) {
				removeSource();
				return;
			}

			if (!world.isBlockLoaded(source))
				return;

			TileEntity te = world.getTileEntity(source);
			KineticTileEntity sourceTe = te instanceof KineticTileEntity ? (KineticTileEntity) te : null;
			if (sourceTe == null || sourceTe.speed == 0) {
				removeSource();
				detachKinetics();
				return;
			}
			return;
		}

		if (speed != 0) {
			if (getGeneratedSpeed() == 0)
				speed = 0;
		}
	}

	// ------------------------------------------------------------- network

	public void updateFromNetwork(float maxStress, float currentStress, int networkSize) {
		networkDirty = false;
		this.capacity = maxStress;
		this.stress = currentStress;
		this.networkSize = networkSize;
		boolean overStressedNow = maxStress < currentStress && CreateConfig.stressEnabled;
		markDirty();

		if (overStressedNow != this.overStressed) {
			float prevSpeed = getSpeed();
			this.overStressed = overStressedNow;
			onSpeedChanged(prevSpeed);
			sendData();
		}
	}

	protected Block getStressConfigKey() {
		return getBlockState().getBlock();
	}

	public float calculateStressApplied() {
		float impact = (float) BlockStressValues.getImpact(getStressConfigKey());
		this.lastStressApplied = impact;
		return impact;
	}

	public float calculateAddedStressCapacity() {
		float cap = (float) BlockStressValues.getCapacity(getStressConfigKey());
		this.lastCapacityProvided = cap;
		return cap;
	}

	public void onSpeedChanged(float previousSpeed) {
		boolean fromOrToZero = (previousSpeed == 0) != (getSpeed() == 0);
		boolean directionSwap = !fromOrToZero && Math.signum(previousSpeed) != Math.signum(getSpeed());
		if (fromOrToZero || directionSwap)
			flickerTally = getFlickerScore() + 5;
		markDirty();
	}

	public int getFlickerScore() {
		return flickerTally;
	}

	public float getGeneratedSpeed() {
		return 0;
	}

	public boolean isSource() {
		return getGeneratedSpeed() != 0;
	}

	public float getSpeed() {
		if (overStressed)
			return 0;
		return getTheoreticalSpeed();
	}

	public float getTheoreticalSpeed() {
		return speed;
	}

	public void setSpeed(float speed) {
		this.speed = speed;
	}

	public boolean isOverStressed() {
		return overStressed;
	}

	public float getNetworkStress() {
		return stress;
	}

	public float getNetworkCapacity() {
		return capacity;
	}

	public int getNetworkSize() {
		return networkSize;
	}

	public boolean hasSource() {
		return source != null;
	}

	public void setSource(BlockPos source) {
		this.source = source;
		if (world == null || world.isRemote)
			return;

		TileEntity te = world.getTileEntity(source);
		if (!(te instanceof KineticTileEntity)) {
			removeSource();
			return;
		}
		setNetwork(((KineticTileEntity) te).network);
	}

	public void removeSource() {
		float prevSpeed = getSpeed();

		speed = 0;
		source = null;
		setNetwork(null);

		onSpeedChanged(prevSpeed);
	}

	public void setNetwork(Long networkIn) {
		if (network == networkIn || (network != null && network.equals(networkIn)))
			return;
		if (network != null) {
			KineticNetwork old = getOrCreateNetwork();
			if (old != null)
				old.remove(this);
		}

		network = networkIn;
		markDirty();

		if (networkIn == null)
			return;

		KineticNetwork net = getOrCreateNetwork();
		net.initialized = true;
		net.add(this);
	}

	public KineticNetwork getOrCreateNetwork() {
		return TorquePropagator.getOrCreateNetworkFor(this);
	}

	public boolean hasNetwork() {
		return network != null;
	}

	public void attachKinetics() {
		updateSpeed = false;
		RotationPropagator.handleAdded(world, pos, this);
	}

	public void detachKinetics() {
		RotationPropagator.handleRemoved(world, pos, getTheoreticalSpeed(), RotationPropagator.getPotentialNeighbourLocations(this));
	}

	public boolean needsSpeedUpdate() {
		return updateSpeed;
	}

	public IBlockState getBlockState() {
		return world.getBlockState(pos);
	}

	// ---------------------------------------------------- extension points

	/** Смещение угла (в градусах) для синхронизации зацепления шестерён и т.п. */
	public float getRotationAngleOffset(EnumFacing.Axis axis) {
		return 0;
	}

	/** Множитель скорости при передаче через ось в направлении direction (коробки передач переопределяют). */
	public float getAxisSpeedModifier(EnumFacing direction) {
		return 1;
	}

	/** Дополнительные позиции, где ищутся соседи по сети. */
	public List<BlockPos> addPropagationLocations(IRotate block, IBlockState state, List<BlockPos> neighbours) {
		if (!canPropagateDiagonally(block, state))
			return neighbours;

		EnumFacing.Axis axis = block.getRotationAxis(state);
		for (int x = -1; x <= 1; x++)
			for (int y = -1; y <= 1; y++)
				for (int z = -1; z <= 1; z++) {
					if (AxisUtil.choose(axis, x, y, z) != 0)
						continue;
					if (x * x + y * y + z * z != 2)
						continue;
					neighbours.add(pos.add(x, y, z));
				}
		return neighbours;
	}

	/** Малые шестерни ищут соседей по диагонали в своей плоскости (там зацепляются большие). */
	public boolean canPropagateDiagonally(IRotate block, IBlockState state) {
		return ICogWheel.isSmallCog(state);
	}

	/**
	 * Пользовательское правило передачи вращения. Возвращает множитель скорости или 0,
	 * если стандартные правила должны примениться.
	 */
	public float propagateRotationTo(KineticTileEntity target, IBlockState stateFrom, IBlockState stateTo, Vec3i diff,
		boolean connectedViaAxes, boolean connectedViaCogs) {
		return 0;
	}

	public boolean isCustomConnection(KineticTileEntity other, IBlockState state, IBlockState otherState) {
		return false;
	}

	// ----------------------------------------------------------------- sync

	public void sendData() {
		if (world != null && !world.isRemote) {
			IBlockState state = world.getBlockState(pos);
			world.notifyBlockUpdate(pos, state, state, 2);
		}
	}

	private void clearKineticInformation() {
		speed = 0;
		source = null;
		network = null;
		overStressed = false;
		stress = 0;
		capacity = 0;
		networkSize = 0;
		lastStressApplied = 0;
		lastCapacityProvided = 0;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		compound = super.writeToNBT(compound);
		compound.setFloat("Speed", speed);

		if (needsSpeedUpdate())
			compound.setBoolean("NeedsSpeedUpdate", true);

		if (hasSource())
			compound.setLong("Source", source.toLong());

		if (hasNetwork()) {
			NBTTagCompound net = new NBTTagCompound();
			net.setLong("Id", network);
			net.setFloat("Stress", stress);
			net.setFloat("Capacity", capacity);
			net.setInteger("Size", networkSize);
			if (lastStressApplied != 0)
				net.setFloat("AddedStress", lastStressApplied);
			if (lastCapacityProvided != 0)
				net.setFloat("AddedCapacity", lastCapacityProvided);
			compound.setTag("Network", net);
		}
		return compound;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		clearKineticInformation();

		speed = compound.getFloat("Speed");
		updateSpeed = compound.getBoolean("NeedsSpeedUpdate");

		if (compound.hasKey("Source"))
			source = BlockPos.fromLong(compound.getLong("Source"));

		if (compound.hasKey("Network")) {
			NBTTagCompound net = compound.getCompoundTag("Network");
			network = net.getLong("Id");
			stress = net.getFloat("Stress");
			capacity = net.getFloat("Capacity");
			networkSize = net.getInteger("Size");
			lastStressApplied = net.getFloat("AddedStress");
			lastCapacityProvided = net.getFloat("AddedCapacity");
			overStressed = capacity < stress && CreateConfig.stressEnabled;
		}
	}

	@Override
	public NBTTagCompound getUpdateTag() {
		return writeToNBT(new NBTTagCompound());
	}

	@Override
	public SPacketUpdateTileEntity getUpdatePacket() {
		return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
	}

	@Override
	public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
		readFromNBT(pkt.getNbtCompound());
	}

	@Override
	public boolean shouldRefresh(net.minecraft.world.World world, BlockPos pos, IBlockState oldState,
		IBlockState newSate) {
		return oldState.getBlock() != newSate.getBlock();
	}

	@Override
	public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
		return new net.minecraft.util.math.AxisAlignedBB(pos).grow(1);
	}
}

package net.create12.client;

import net.create12.kinetics.crank.HandCrankTileEntity;
import net.create12.kinetics.gearbox.GearboxTileEntity;
import net.create12.kinetics.motor.CreativeMotorTileEntity;
import net.create12.kinetics.simpleRelays.SimpleKineticTileEntity;
import net.create12.kinetics.transmission.ClutchTileEntity;
import net.create12.kinetics.transmission.GearshiftTileEntity;
import net.create12.kinetics.waterwheel.WaterWheelTileEntity;
import net.minecraftforge.fml.client.registry.ClientRegistry;

/**
 * Привязка TESR к кинетическим TileEntity. Для каждого класса привязка нужна отдельно.
 */
public class KineticRenderers {

	public static void register() {
		ClientRegistry.bindTileEntitySpecialRenderer(SimpleKineticTileEntity.class, new KineticRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(CreativeMotorTileEntity.class, new KineticRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(GearboxTileEntity.class, new KineticRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(ClutchTileEntity.class, new KineticRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(GearshiftTileEntity.class, new KineticRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(HandCrankTileEntity.class, new HandCrankRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(WaterWheelTileEntity.class, new WaterWheelRenderer());
	}
}

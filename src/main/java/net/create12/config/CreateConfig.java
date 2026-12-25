package net.create12.config;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/**
 * Единый конфиг мода (config/create.cfg). Значения читаются один раз в preInit.
 */
public class CreateConfig {

	/** Максимальная скорость вращения (RPM); при превышении блок ломается. */
	public static int maxRotationSpeed = 256;
	/** Как часто (в тиках) кинетический блок проверяет корректность своего источника. */
	public static int kineticValidationFrequency = 60;
	/** Включена ли система нагрузки (stress). */
	public static boolean stressEnabled = true;
	/** Множитель нагрузки от потребителей. */
	public static double stressImpactMultiplier = 1.0;
	/** Множитель ёмкости генераторов. */
	public static double stressCapacityMultiplier = 1.0;
	/** Начальная скорость креативного мотора. */
	public static int creativeMotorDefaultSpeed = 16;

	public static void load(File file) {
		Configuration cfg = new Configuration(file);
		try {
			cfg.load();
			String k = "kinetics";
			maxRotationSpeed = cfg.getInt("maxRotationSpeed", k, 256, 1, 65536,
				"Максимальная скорость вращения (RPM). Выше этого значения блок ломается.");
			kineticValidationFrequency = cfg.getInt("kineticValidationFrequency", k, 60, 5, 1200,
				"Период проверки источника вращения (тики).");
			stressEnabled = cfg.getBoolean("stressEnabled", k, true, "Включить систему нагрузки.");
			stressImpactMultiplier = cfg.getFloat("stressImpactMultiplier", k, 1.0f, 0f, 1000f,
				"Множитель нагрузки потребителей.");
			stressCapacityMultiplier = cfg.getFloat("stressCapacityMultiplier", k, 1.0f, 0f, 1000f,
				"Множитель ёмкости генераторов.");
			creativeMotorDefaultSpeed = cfg.getInt("creativeMotorDefaultSpeed", k, 16, 1, 256,
				"Начальная скорость креативного мотора (RPM).");
		} finally {
			if (cfg.hasChanged())
				cfg.save();
		}
	}
}

package net.create12.util;

import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Вектор течения жидкости в блоке (аналог Fluid.getFlow из новых версий).
 * Повторяет расчёт ванильного BlockLiquid, который в 1.12.2 недоступен снаружи.
 */
public class FluidFlow {

	public static Vec3d getFlow(World world, BlockPos pos) {
		IBlockState state = world.getBlockState(pos);
		if (!(state.getBlock() instanceof BlockLiquid))
			return Vec3d.ZERO;

		Material material = state.getMaterial();
		int own = effectiveDecay(world, pos, material);
		double x = 0, z = 0;

		for (EnumFacing f : EnumFacing.Plane.HORIZONTAL) {
			BlockPos neighbour = pos.offset(f);
			int d = effectiveDecay(world, neighbour, material);
			if (d < 0) {
				if (!world.getBlockState(neighbour).getMaterial().blocksMovement()) {
					d = effectiveDecay(world, neighbour.down(), material);
					if (d >= 0) {
						int k = d - (own - 8);
						x += f.getFrontOffsetX() * k;
						z += f.getFrontOffsetZ() * k;
					}
				}
			} else {
				int k = d - own;
				x += f.getFrontOffsetX() * k;
				z += f.getFrontOffsetZ() * k;
			}
		}

		Vec3d flow = new Vec3d(x, 0, z);

		if (state.getValue(BlockLiquid.LEVEL) >= 8) {
			for (EnumFacing f : EnumFacing.Plane.HORIZONTAL) {
				BlockPos neighbour = pos.offset(f);
				if (blocksSide(world, neighbour, f, material) || blocksSide(world, neighbour.up(), f, material)) {
					flow = flow.normalize().addVector(0, -6, 0);
					break;
				}
			}
		}
		return flow.normalize();
	}

	private static int effectiveDecay(World world, BlockPos pos, Material material) {
		IBlockState state = world.getBlockState(pos);
		if (state.getMaterial() != material || !(state.getBlock() instanceof BlockLiquid))
			return -1;
		int level = state.getValue(BlockLiquid.LEVEL);
		return level >= 8 ? 0 : level;
	}

	private static boolean blocksSide(World world, BlockPos pos, EnumFacing side, Material liquid) {
		IBlockState state = world.getBlockState(pos);
		if (state.getMaterial() == liquid)
			return false;
		return state.getBlockFaceShape(world, pos, side) == BlockFaceShape.SOLID;
	}

	/** Поворот вектора на 90 градусов вокруг оси (правая система координат). */
	public static Vec3d rotate90(Vec3d v, EnumFacing.Axis axis) {
		switch (axis) {
		case X:
			return new Vec3d(v.x, -v.z, v.y);
		case Y:
			return new Vec3d(v.z, v.y, -v.x);
		default:
			return new Vec3d(-v.y, v.x, v.z);
		}
	}
}

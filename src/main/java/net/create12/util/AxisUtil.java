package net.create12.util;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing.Axis;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

public class AxisUtil {

	public static final EnumFacing[] DIRECTIONS = EnumFacing.values();

	public static int choose(Axis axis, int x, int y, int z) {
		switch (axis) {
		case X:
			return x;
		case Y:
			return y;
		default:
			return z;
		}
	}

	public static int choose(Axis axis, Vec3i v) {
		return choose(axis, v.getX(), v.getY(), v.getZ());
	}

	public static int manhattan(Vec3i v) {
		return Math.abs(v.getX()) + Math.abs(v.getY()) + Math.abs(v.getZ());
	}

	public static int lengthSq(Vec3i v) {
		return v.getX() * v.getX() + v.getY() * v.getY() + v.getZ() * v.getZ();
	}

	public static EnumFacing nearest(Vec3i v) {
		return EnumFacing.getFacingFromVector(v.getX(), v.getY(), v.getZ());
	}

	public static EnumFacing positive(Axis axis) {
		switch (axis) {
		case X:
			return EnumFacing.EAST;
		case Y:
			return EnumFacing.UP;
		default:
			return EnumFacing.SOUTH;
		}
	}

	/** Третья ось, отличная от двух заданных; если оси совпадают, возвращает первую. */
	public static Axis other(Axis a, Axis b) {
		if (a == b)
			return a;
		for (Axis axis : Axis.values())
			if (axis != a && axis != b)
				return axis;
		return a;
	}

	public static BlockPos offset(BlockPos pos, Vec3i v) {
		return pos.add(v.getX(), v.getY(), v.getZ());
	}

	/** Брус вдоль оси axis с поперечным сечением [lo, hi] (в пикселях модели, 0..16). */
	public static net.minecraft.util.math.AxisAlignedBB pole(Axis axis, double lo, double hi) {
		lo /= 16d;
		hi /= 16d;
		switch (axis) {
		case X:
			return new net.minecraft.util.math.AxisAlignedBB(0, lo, lo, 1, hi, hi);
		case Y:
			return new net.minecraft.util.math.AxisAlignedBB(lo, 0, lo, hi, 1, hi);
		default:
			return new net.minecraft.util.math.AxisAlignedBB(lo, lo, 0, hi, 1, hi);
		}
	}

	/** Плоская пластина, перпендикулярная оси: по оси толщина [tLo, tHi], в плоскости [lo, hi]. */
	public static net.minecraft.util.math.AxisAlignedBB plate(Axis axis, double lo, double hi, double tLo, double tHi) {
		lo /= 16d;
		hi /= 16d;
		tLo /= 16d;
		tHi /= 16d;
		switch (axis) {
		case X:
			return new net.minecraft.util.math.AxisAlignedBB(tLo, lo, lo, tHi, hi, hi);
		case Y:
			return new net.minecraft.util.math.AxisAlignedBB(lo, tLo, lo, hi, tHi, hi);
		default:
			return new net.minecraft.util.math.AxisAlignedBB(lo, lo, tLo, hi, hi, tHi);
		}
	}

	/** Поворачивает брус, заданный для направления UP, в направление facing (брус симметричен относительно своей оси). */
	public static net.minecraft.util.math.AxisAlignedBB orientFromUp(net.minecraft.util.math.AxisAlignedBB b, EnumFacing f) {
		switch (f) {
		case DOWN:
			return new net.minecraft.util.math.AxisAlignedBB(b.minX, 1 - b.maxY, b.minZ, b.maxX, 1 - b.minY, b.maxZ);
		case NORTH:
			return new net.minecraft.util.math.AxisAlignedBB(b.minX, b.minZ, 1 - b.maxY, b.maxX, b.maxZ, 1 - b.minY);
		case SOUTH:
			return new net.minecraft.util.math.AxisAlignedBB(b.minX, b.minZ, b.minY, b.maxX, b.maxZ, b.maxY);
		case EAST:
			return new net.minecraft.util.math.AxisAlignedBB(b.minY, b.minZ, b.minX, b.maxY, b.maxZ, b.maxX);
		case WEST:
			return new net.minecraft.util.math.AxisAlignedBB(1 - b.maxY, b.minZ, b.minX, 1 - b.minY, b.maxZ, b.maxX);
		default:
			return b;
		}
	}
}

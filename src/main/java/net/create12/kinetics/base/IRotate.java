package net.create12.kinetics.base;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/**
 * Реализуется блоками, участвующими в кинетической сети.
 */
public interface IRotate {

	/** Есть ли у блока вал (соединение «осью») в направлении face. */
	boolean hasShaftTowards(IBlockAccess world, BlockPos pos, IBlockState state, EnumFacing face);

	/** Ось вращения блока. */
	EnumFacing.Axis getRotationAxis(IBlockState state);
}

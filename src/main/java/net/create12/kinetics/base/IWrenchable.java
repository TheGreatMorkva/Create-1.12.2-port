package net.create12.kinetics.base;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Блоки, которые можно вращать гаечным ключом (ПКМ без Shift). Shift+ПКМ разбирает блок.
 */
public interface IWrenchable {

	EnumActionResult onWrenched(IBlockState state, World world, BlockPos pos, EnumFacing face, EntityPlayer player);
}

package net.create12.item;

import net.create12.CreateTab;
import net.create12.kinetics.base.IWrenchable;
import net.create12.kinetics.base.KineticTileEntity;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

/**
 * Гаечный ключ. ПКМ: повернуть блок вокруг оси выбранной грани. Shift+ПКМ: разобрать блок.
 * Если блок повернуть нельзя, показывает его скорость и нагрузку сети.
 */
public class ItemWrench extends Item {

	public ItemWrench() {
		setCreativeTab(CreateTab.INSTANCE);
		setMaxStackSize(1);
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing,
		float hitX, float hitY, float hitZ) {
		IBlockState state = world.getBlockState(pos);

		if (!(state.getBlock() instanceof IWrenchable))
			return EnumActionResult.PASS;

		if (player.isSneaking()) {
			if (!world.isRemote && !player.isCreative())
				world.destroyBlock(pos, true);
			else if (!world.isRemote)
				world.destroyBlock(pos, false);
			return EnumActionResult.SUCCESS;
		}

		EnumActionResult result = ((IWrenchable) state.getBlock()).onWrenched(state, world, pos, facing, player);
		if (result != EnumActionResult.PASS)
			return result;

		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(pos);
			if (te instanceof KineticTileEntity) {
				KineticTileEntity kte = (KineticTileEntity) te;
				String text = String.format("Скорость: %.0f RPM | Нагрузка сети: %.0f / %.0f%s", kte.getSpeed(),
					kte.getNetworkStress(), kte.getNetworkCapacity(), kte.isOverStressed() ? " (перегрузка)" : "");
				player.sendStatusMessage(new TextComponentString(text), true);
			}
		}
		return EnumActionResult.SUCCESS;
	}
}

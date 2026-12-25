package net.create12.kinetics.motor;

import net.create12.kinetics.base.DirectionalKineticBlock;
import net.create12.util.AxisUtil;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Креативный мотор: бесконечный источник вращения. Вал выходит из стороны FACING.
 * ПКМ пустой рукой удваивает скорость (16, 32, ... 256, затем снова 16), Shift+ПКМ меняет направление вращения.
 */
public class CreativeMotorBlock extends DirectionalKineticBlock {

	private static final AxisAlignedBB BODY_UP = new AxisAlignedBB(3 / 16d, 0, 3 / 16d, 13 / 16d, 14 / 16d, 13 / 16d);

	public CreativeMotorBlock() {
		super(Material.ROCK, SoundType.STONE);
		setHarvestLevel("pickaxe", 0);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new CreativeMotorTileEntity();
	}

	@Override
	public boolean hasStaticModel() {
		return true;
	}

	@Override
	public EnumFacing[] getShaftHalfFacings(IBlockState state) {
		return new EnumFacing[] { state.getValue(FACING) };
	}

	@Override
	public boolean hasShaftTowards(IBlockAccess world, BlockPos pos, IBlockState state, EnumFacing face) {
		return face == state.getValue(FACING);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		return AxisUtil.orientFromUp(BODY_UP, state.getValue(FACING));
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
		EnumFacing side, float hitX, float hitY, float hitZ) {
		if (hand != EnumHand.MAIN_HAND || !player.getHeldItem(hand).isEmpty())
			return false;
		if (world.isRemote)
			return true;

		TileEntity te = world.getTileEntity(pos);
		if (!(te instanceof CreativeMotorTileEntity))
			return false;
		CreativeMotorTileEntity motor = (CreativeMotorTileEntity) te;

		int current = motor.getConfiguredSpeed();
		int next;
		if (player.isSneaking()) {
			next = -current;
		} else {
			int abs = Math.abs(current);
			abs = abs >= CreativeMotorTileEntity.MAX_SPEED ? 16 : abs * 2;
			next = current < 0 ? -abs : abs;
		}
		motor.setConfiguredSpeed(next);
		player.sendStatusMessage(new TextComponentString("Скорость мотора: " + motor.getConfiguredSpeed() + " RPM"), true);
		return true;
	}
}

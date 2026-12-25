package net.create12.kinetics.waterwheel;

import net.create12.kinetics.base.DirectionalKineticBlock;
import net.create12.util.AxisUtil;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Водяное колесо. Ступица рисуется чанком, само колесо (OBJ) вращает TESR.
 */
public class WaterWheelBlock extends DirectionalKineticBlock {

	public WaterWheelBlock() {
		super(Material.WOOD, SoundType.WOOD);
		setHarvestLevel("axe", 0);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new WaterWheelTileEntity();
	}

	@Override
	public boolean hasStaticModel() {
		return true;
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY,
		float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
		return getDefaultState().withProperty(FACING, AxisUtil.positive(facing.getAxis()));
	}

	@Override
	public boolean hasShaftTowards(IBlockAccess world, BlockPos pos, IBlockState state, EnumFacing face) {
		return state.getValue(FACING).getAxis() == face.getAxis();
	}
}

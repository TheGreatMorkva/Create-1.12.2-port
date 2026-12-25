package net.create12.kinetics.gearbox;

import java.util.ArrayList;
import java.util.List;

import net.create12.kinetics.base.RotatedPillarKineticBlock;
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
 * Коробка передач: валы выходят на все стороны, кроме двух вдоль оси блока.
 * Обычно ставится вертикально (ось Y); при установке с Shift ось горизонтальная (как «вертикальная коробка» оригинала).
 */
public class GearboxBlock extends RotatedPillarKineticBlock {

	public GearboxBlock() {
		super(Material.WOOD, SoundType.WOOD);
		setHarvestLevel("axe", 0);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new GearboxTileEntity();
	}

	@Override
	public boolean hasStaticModel() {
		return true;
	}

	@Override
	public EnumFacing[] getShaftHalfFacings(IBlockState state) {
		EnumFacing.Axis boxAxis = state.getValue(AXIS);
		List<EnumFacing> list = new ArrayList<>();
		for (EnumFacing f : EnumFacing.values())
			if (f.getAxis() != boxAxis)
				list.add(f);
		return list.toArray(new EnumFacing[0]);
	}

	@Override
	public boolean hasShaftTowards(IBlockAccess world, BlockPos pos, IBlockState state, EnumFacing face) {
		return face.getAxis() != state.getValue(AXIS);
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY,
		float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
		if (placer != null && placer.isSneaking()) {
			EnumFacing look = placer.getHorizontalFacing();
			EnumFacing.Axis axis = facing.getAxis().isHorizontal() ? facing.getAxis() : look.getAxis();
			return getDefaultState().withProperty(AXIS, axis);
		}
		return getDefaultState().withProperty(AXIS, EnumFacing.Axis.Y);
	}
}

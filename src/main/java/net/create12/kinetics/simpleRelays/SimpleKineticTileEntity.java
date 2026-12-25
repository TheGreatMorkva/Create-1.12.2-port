package net.create12.kinetics.simpleRelays;

import java.util.List;

import net.create12.kinetics.base.ICogWheel;
import net.create12.kinetics.base.IRotate;
import net.create12.kinetics.base.KineticTileEntity;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;

/**
 * Простой передаточный блок (вал, шестерня). Большая шестерня ищет соседей по всем диагоналям.
 */
public class SimpleKineticTileEntity extends KineticTileEntity {

	@Override
	public List<BlockPos> addPropagationLocations(IRotate block, IBlockState state, List<BlockPos> neighbours) {
		if (!ICogWheel.isLargeCog(state))
			return super.addPropagationLocations(block, state, neighbours);

		for (int x = -1; x <= 1; x++)
			for (int y = -1; y <= 1; y++)
				for (int z = -1; z <= 1; z++)
					if (x * x + y * y + z * z == 2)
						neighbours.add(pos.add(x, y, z));
		return neighbours;
	}
}

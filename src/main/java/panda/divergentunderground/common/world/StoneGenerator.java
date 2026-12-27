package panda.divergentunderground.common.world;

import java.util.Map;
import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;
import panda.divergentunderground.common.blocks.BlockHardStone;
import panda.divergentunderground.init.ModBlocks;
import panda.divergentunderground.integration.HardVariants;

public class StoneGenerator implements IWorldGenerator {
	public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
		if(!(world instanceof WorldServer)) {
			return;
		}

		// The usual offset reaches into chunks whose turn has not come yet. Strata mods skip any stone that is
		// already hard, so with one of those only touch the chunk they have just finished.
		int offset = HardVariants.hasStrataMod() ? 0 : 8;
		int x = chunkX * 16 + offset;
		int z = chunkZ * 16 + offset;
		Map<IBlockState, BlockHardStone> replacements = ModBlocks.getReplacements();

		for (int x1 = x; x1 < x + 16; x1++) {
			for (int z1 = z; z1 < z + 16; z1++) {
				int y = world.getTopSolidOrLiquidBlock(new BlockPos(x1, 0, z1)).getY();
				for (int y1 = y; y1 >= 0; y1--) {
					BlockPos pos = new BlockPos(x1, y1, z1);
					IBlockState state = world.getBlockState(pos);
	
					BlockHardStone hardstone = replacements.get(state);
					if(hardstone != null){
						hardstone.doStoneReplace(world, pos, y, y1);
					}
				}
			}            
		}
	}   
}

package panda.divergentunderground.integration;

import java.util.Collection;

import net.minecraft.block.state.IBlockState;
import panda.divergentunderground.DivergentUnderground;
import panda.divergentunderground.common.blocks.BlockHardStone;
import panda.divergentunderground.experimental.CompatibilityPlugin;
import panda.divergentunderground.experimental.ICompatibilityPlugin;
import panda.divergentunderground.init.ModBlocks;

/**
 * Geolosys looks for exact blocks, both when it places deposits and when the prospector's pick searches for them.
 * This adds the hard blocks to its public lists (by reflection, so that it is not needed to build this mod).
 */
@CompatibilityPlugin("geolosys")
public class GeolosysCompat implements ICompatibilityPlugin {

	@Override
	public void postInit() {
		try {
			Class<?> api = Class.forName("com.oitsjustjose.geolosys.common.api.GeolosysAPI");
			Collection<IBlockState> replaceable = list(api, "replacementMats");
			Collection<IBlockState> prospectable = list(api, "proPickExtras");

			for (BlockHardStone hard : ModBlocks.hardStones) {
				if (!hard.isUsable()) {
					continue;
				}
				String mod = hard.getAlias().getBlock().getRegistryName().getNamespace();
				for (IBlockState state : hard.getBlockState().getValidStates()) {
					if (!hard.isOre() && replaceable.contains(hard.getAlias())) {
						replaceable.add(state);
					} else if (hard.isOre() && mod.equals("geolosys")) {
						prospectable.add(state);
					}
				}
			}
		} catch (ReflectiveOperationException e) {
			DivergentUnderground.logger.warn("This version of Geolosys is not supported: its prospector's pick won't find hard ores", e);
		}
	}

	@SuppressWarnings("unchecked")
	private static Collection<IBlockState> list(Class<?> api, String name) throws ReflectiveOperationException {
		return (Collection<IBlockState>) api.getField(name).get(null);
	}
}

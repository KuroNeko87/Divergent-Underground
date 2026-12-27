package panda.divergentunderground.common.blocks;

import java.util.List;
import java.util.Random;

import javax.annotation.Nullable;

import akka.japi.Pair;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import panda.divergentunderground.registries.OreRegistry;

/**
 * A hard version of another mod's block, looked up by registry name.
 * It has no assets of its own: it is drawn with the model of the block it stands in for,
 * and drops whatever that block drops (plus rocks, if it sits in a stone that has them).
 */
public class BlockHardVariant extends BlockHardStone {

	@Nullable
	private final Item rock;

	public BlockHardVariant(IBlockState replacement, int type, @Nullable Item rock) {
		super(replacement, type, "");
		this.rock = rock;
	}

	@Override
	public float getBlockHardness(IBlockState state, World world, BlockPos pos) {
		// Asked for at the time of use: some mods only settle their hardness after registration
		return getAlias().getBlock().getBlockHardness(getAlias(), world, pos);
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune) {
		return rock != null ? rock : Items.AIR;
	}

	@Override
	protected void convertDrops(List<ItemStack> drops, Random rand, int fortune) {
		super.convertDrops(drops, rand, fortune);
		// A variant of an ore that has a rock (iron in basalt, dense copper...) gives those rocks too
		for (int i = 0; i < drops.size(); i++) {
			ItemStack stack = drops.get(i);
			ItemStack ore = OreRegistry.getOres(new Pair(Block.getBlockFromItem(stack.getItem()), stack.getMetadata()));
			if (!ore.isEmpty()) {
				ore.setCount(stack.getCount());
				drops.set(i, ore);
			}
		}
	}

	@Override
	public String getLocalizedName() {
		ItemStack stack = getAliasStack();
		return stack.isEmpty() ? getAlias().getBlock().getLocalizedName() : stack.getDisplayName();
	}

	@Override
	public boolean canRenderInLayer(IBlockState state, BlockRenderLayer layer) {
		return getAlias().getBlock().canRenderInLayer(getAlias(), layer);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public boolean addDestroyEffects(World world, BlockPos pos, ParticleManager manager) {
		manager.addBlockDestroyEffects(pos, getAlias());
		return true;
	}
}

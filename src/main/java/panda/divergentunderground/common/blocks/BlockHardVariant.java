package panda.divergentunderground.common.blocks;

import java.util.List;
import java.util.Random;

import javax.annotation.Nullable;

import akka.japi.Pair;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.init.Biomes;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import panda.divergentunderground.ConfigDivergentUnderground;
import panda.divergentunderground.registries.OreRegistry;

/**
 * A hard version of another mod's block, looked up by registry name.
 * It has no assets of its own: it is drawn with the model of the block it stands in for,
 * and drops whatever that block drops (plus rocks, if it sits in a stone that has them).
 */
public class BlockHardVariant extends BlockHardStone {

	@Nullable
	private final Item rock;
	private final boolean metallurgy;

	/**
	 * The softest an ore of each mining level can be, which is also the hardest one of the level before can be.
	 * An ore keeps its own hardness between those, so a higher level is never the easier one to mine.
	 */
	private static final float[] LEVEL_HARDNESS = { 1.5F, 2.0F, 3.0F, 4.0F, 5.0F, 6.5F, 8.0F };

	/** Blocks asked for their light look for themselves in the world, and would ask us right back if they were not there. */
	private final IBlockAccess aliasWorld = new IBlockAccess() {
		@Override
		public TileEntity getTileEntity(BlockPos pos) {
			return null;
		}

		@Override
		public int getCombinedLight(BlockPos pos, int lightValue) {
			return lightValue;
		}

		@Override
		public IBlockState getBlockState(BlockPos pos) {
			return getAlias();
		}

		@Override
		public boolean isAirBlock(BlockPos pos) {
			return false;
		}

		@Override
		public Biome getBiome(BlockPos pos) {
			return Biomes.PLAINS;
		}

		@Override
		public int getStrongPower(BlockPos pos, EnumFacing direction) {
			return 0;
		}

		@Override
		public WorldType getWorldType() {
			return WorldType.DEFAULT;
		}

		@Override
		public boolean isSideSolid(BlockPos pos, EnumFacing side, boolean fallback) {
			return fallback;
		}
	};

	public BlockHardVariant(IBlockState replacement, int type, @Nullable Item rock) {
		super(replacement, type, "");
		this.rock = rock;
		this.metallurgy = type != 0 && replacement.getBlock().getRegistryName().getNamespace().equals("metallurgy");
	}

	@Override
	public float getBlockHardness(IBlockState state, World world, BlockPos pos) {
		// Asked for at the time of use: some mods only settle their hardness after registration
		float hardness = getAlias().getBlock().getBlockHardness(getAlias(), world, pos);
		if (!followsMiningLevel() || hardness < 0) {
			return hardness;
		}
		int level = getAlias().getBlock().getHarvestLevel(getAlias());
		if (level < 0) {
			return hardness;
		}
		if (level >= LEVEL_HARDNESS.length - 1) {
			return Math.max(hardness, LEVEL_HARDNESS[LEVEL_HARDNESS.length - 1]);
		}
		return MathHelper.clamp(hardness, LEVEL_HARDNESS[level], LEVEL_HARDNESS[level + 1]);
	}

	@Override
	public int getHarvestLevel(IBlockState state) {
		// Depth would ask for a diamond pickaxe for ores that are only found deep down, like osmium, whatever their level
		return followsMiningLevel() ? getAlias().getBlock().getHarvestLevel(getAlias()) : super.getHarvestLevel(state);
	}

	/** Metallurgy has mining levels up to 7, and its ores are balanced around those instead of the depth. */
	private boolean followsMiningLevel() {
		return metallurgy && ConfigDivergentUnderground.balanceMetallurgy;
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

	@Override
	public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
		return getAlias().getBlock().getLightValue(getAlias(), aliasWorld, BlockPos.ORIGIN);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public boolean addDestroyEffects(World world, BlockPos pos, ParticleManager manager) {
		manager.addBlockDestroyEffects(pos, getAlias());
		return true;
	}
}

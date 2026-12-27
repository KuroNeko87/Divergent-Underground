package panda.divergentunderground.integration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import com.google.common.base.CaseFormat;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.IForgeRegistry;
import panda.divergentunderground.ConfigDivergentUnderground;
import panda.divergentunderground.DivergentUnderground;
import panda.divergentunderground.common.blocks.BlockHardStone;
import panda.divergentunderground.common.blocks.BlockHardVariant;
import panda.divergentunderground.common.items.ItemHardVariant;
import panda.divergentunderground.init.ModBlocks;
import panda.divergentunderground.init.ModItems;
import panda.divergentunderground.registries.OreRegistry;
import panda.divergentunderground.registries.RockRegistry;

/**
 * Hard versions of other mods' ores and stones, found by registry name.
 *
 * Nothing here touches another mod's classes, so a mod that is missing, updated or has some of its ores
 * turned off simply yields fewer blocks instead of a crash. To support another ore, add a line to addKnown.
 */
public class HardVariants {

	private static final int STONE = 0;
	private static final int ORE = 1;

	/** Block IDs left free for mods that register after us. */
	private static final int SPARE_IDS = 128;

	/** Every variant created, with the item its ore drops as (null if it keeps its own drops). */
	private static final Map<BlockHardVariant, Item> VARIANTS = new LinkedHashMap<>();
	private static final Map<BlockHardVariant, Item> HOST_ROCKS = new LinkedHashMap<>();
	private static final Map<BlockHardVariant, String> METALS = new LinkedHashMap<>();
	private static final Set<IBlockState> TAKEN = new HashSet<>();
	private static int maxId = -1;
	private static int noRoom = 0;

	private static final String[] MINERALOGY = {
			"andesite", "basalt", "diorite", "granite", "rhyolite", "pegmatite", "diabase", "gabbro", "peridotite",
			"basaltic_glass", "scoria", "tuff", "shale", "conglomerate", "dolomite", "limestone", "marble", "siltstone",
			"slate", "schist", "gneiss", "phyllite", "amphibolite", "hornfels", "quartzite", "novaculite",
			"chert", "gypsum", "chalk", "rock_salt", "pumice" };

	private static final String[] BASE_METALS = {
			"antimony", "bismuth", "copper", "cupronickel", "lead", "mercury", "nickel", "pewter", "platinum",
			"silver", "tin", "zinc" };

	private static final String[] METALLURGY = {
			"adamantine", "astral_silver", "atlarus", "carmot", "copper", "deep_iron", "infuscolium", "manganese",
			"mithril", "orichalcum", "osmium", "oureclase", "platinum", "prometheum", "rubracium", "silver", "tin", "zinc" };

	private static final String[] METALLURGY_NETHER = {
			"alduorite", "ceruclase", "ignatius", "kalendrite", "lemurite", "lutetium", "midasium", "sanguinite",
			"shadow_iron", "vulcanite", "vyroxeres" };

	public static Set<BlockHardVariant> all() {
		return VARIANTS.keySet();
	}

	@Nullable
	public static Item getOreItem(BlockHardVariant variant) {
		return VARIANTS.get(variant);
	}

	private void addKnown(IForgeRegistry<Block> registry) {
		Item stone = ModItems.ROCK_STONE;
		Item nether = ModItems.ROCK_NETHERRACK;
		Item end = ModItems.ROCK_ENDSTONE;

		// Base Metals
		for (String metal : BASE_METALS) {
			add(registry, "basemetals:" + metal + "_ore", 0, ORE, stone, metal);
		}
		add(registry, "basemetals:adamantine_ore", 0, ORE, nether, "adamantine");
		add(registry, "basemetals:coldiron_ore", 0, ORE, nether, "coldiron");
		add(registry, "basemetals:starsteel_ore", 0, ORE, end, "starsteel");

		// Metallurgy 4: Reforged
		for (String metal : METALLURGY) {
			add(registry, "metallurgy:" + metal + "_ore", 0, ORE, stone, metal);
		}
		for (String metal : METALLURGY_NETHER) {
			add(registry, "metallurgy:" + metal + "_ore", 0, ORE, nether, metal);
		}
		add(registry, "metallurgy:eximite_ore", 0, ORE, end, "eximite");
		add(registry, "metallurgy:meutoite_ore", 0, ORE, end, "meutoite");
		for (String mineral : new String[] { "phosphorite", "potash", "sulfur" }) {
			add(registry, "metallurgy:" + mineral + "_ore", 0, ORE, stone, null);
		}

		// Embers Rekindled
		for (String metal : new String[] { "copper", "lead", "silver", "aluminum", "nickel", "tin" }) {
			add(registry, "embers:ore_" + metal, 0, ORE, stone, metal);
		}
		add(registry, "embers:ore_quartz", 0, ORE, nether, null);

		// Ice and Fire
		add(registry, "iceandfire:silver_ore", 0, ORE, stone, "silver");
		add(registry, "iceandfire:copper_ore", 0, ORE, stone, "copper");
		add(registry, "iceandfire:sapphire_ore", 0, ORE, stone, null);
		add(registry, "iceandfire:ruby_ore", 0, ORE, stone, null);
		add(registry, "iceandfire:amethyst_ore", 0, ORE, stone, null);

		// Thaumcraft
		add(registry, "thaumcraft:ore_amber", 0, ORE, stone, null);
		add(registry, "thaumcraft:ore_cinnabar", 0, ORE, stone, null);
		add(registry, "thaumcraft:ore_quartz", 0, ORE, stone, null);

		// Tech Reborn: 0-4 and 12+ are in the Overworld, 5-7 in the Nether, 8-11 in the End
		for (int meta = 0; meta < 14; meta++) {
			Item host = meta >= 5 && meta <= 7 ? nether : meta >= 8 && meta <= 11 ? end : stone;
			String metal = meta == 1 ? "iridium" : meta == 12 ? "lead" : meta == 13 ? "silver" : null;
			add(registry, "techreborn:ore", meta, ORE, host, metal);
		}
		add(registry, "techreborn:ore2", 0, ORE, stone, "copper");
		add(registry, "techreborn:ore2", 1, ORE, stone, "tin");

		// Geolosys: these drop clusters, which are kept as they are
		for (int meta = 0; meta < 11; meta++) {
			add(registry, "geolosys:ore", meta, ORE, stone, null);
		}
		for (int meta = 0; meta < 7; meta++) {
			add(registry, "geolosys:ore_vanilla", meta, ORE, stone, null);
		}

		// Strata mods: these stones have a cobblestone of their own, so no rocks
		for (String rock : MINERALOGY) {
			add(registry, "mineralogy:" + rock, 0, STONE, null, null);
		}
		for (String family : new String[] { "igneous", "metamorphic", "sedimentary" }) {
			for (int meta = 0; meta < 8; meta++) {
				add(registry, "undergroundbiomes:" + family + "_stone", meta, STONE, null, null);
			}
		}
	}

	/** Mods that build their ores at runtime, one for each ore and stone: there is no list to write down. */
	private void addGenerated(IForgeRegistry<Block> registry) {
		int left = ConfigDivergentUnderground.maxVariantOres;
		int skipped = 0;

		for (Block block : new ArrayList<>(registry.getValuesCollection())) {
			ResourceLocation name = block.getRegistryName();
			Item host = null;
			boolean match = false;

			if (name.getNamespace().equals("osv")) {
				match = true;
			} else if (name.getNamespace().equals("undergroundbiomes")) {
				match = block.getClass().getSimpleName().startsWith("UBOre");
			} else if (name.getNamespace().equals("densemetals")) {
				match = name.getPath().startsWith("dense_");
				host = name.getPath().startsWith("dense_nether_") ? ModItems.ROCK_NETHERRACK : ModItems.ROCK_STONE;
			}
			if (!match) {
				continue;
			}

			for (int meta : usedMetas(block)) {
				if (left <= 0) {
					skipped++;
				} else if (add(registry, name.toString(), meta, ORE, host, null)) {
					left--;
				}
			}
		}
		if (skipped > 0) {
			DivergentUnderground.logger.warn("{} ore variants keep their normal hardness: raise MaxVariantOres in the config to include them", skipped);
		}
	}

	/** Blocks listed by the player, as modid:block or modid:block:meta. */
	private void addConfigured(IForgeRegistry<Block> registry) {
		for (String entry : ConfigDivergentUnderground.extraHardBlocks) {
			String[] parts = entry.trim().split(":");
			if (parts.length < 2 || parts.length > 3) {
				DivergentUnderground.logger.warn("ExtraHardBlocks: '{}' is not of the form modid:block or modid:block:meta", entry);
				continue;
			}
			String name = parts[0] + ":" + parts[1];
			Block block = find(registry, name);
			if (block == null) {
				DivergentUnderground.logger.warn("ExtraHardBlocks: there is no block called '{}'", name);
				continue;
			}
			int type = parts[1].toLowerCase(Locale.ROOT).contains("ore") ? ORE : STONE;
			if (parts.length == 3) {
				try {
					add(registry, name, Integer.parseInt(parts[2]), type, null, null);
				} catch (NumberFormatException e) {
					DivergentUnderground.logger.warn("ExtraHardBlocks: '{}' does not end in a number", entry);
				}
			} else {
				for (int meta : usedMetas(block)) {
					add(registry, name, meta, type, null, null);
				}
			}
		}
	}

	@Nullable
	private static Block find(IForgeRegistry<Block> registry, String name) {
		// getValue would give air for a name that is not there
		ResourceLocation key = new ResourceLocation(name);
		return registry.containsKey(key) ? registry.getValue(key) : null;
	}

	/** Running out of block IDs stops the game, and there are only 4096 without a mod that extends them. */
	private static boolean hasRoom(IForgeRegistry<Block> registry) {
		if (maxId < 0) {
			try {
				maxId = ReflectionHelper.<Integer, ForgeRegistry<?>>getPrivateValue(ForgeRegistry.class, (ForgeRegistry<?>) registry, "max");
			} catch (RuntimeException e) {
				maxId = 4095;
			}
		}
		return registry.getKeys().size() + SPARE_IDS <= maxId;
	}

	private static List<Integer> usedMetas(Block block) {
		List<Integer> metas = new ArrayList<>();
		for (IBlockState state : block.getBlockState().getValidStates()) {
			int meta = block.getMetaFromState(state);
			if (meta >= 0 && meta < 16 && !metas.contains(meta) && block.getStateFromMeta(meta) == state) {
				metas.add(meta);
			}
		}
		return metas;
	}

	private static boolean add(IForgeRegistry<Block> registry, String name, int meta, int type, @Nullable Item host, @Nullable String metal) {
		Block block = find(registry, name);
		if (block == null || block instanceof BlockHardStone || meta < 0 || meta > 15) {
			return false;
		}
		IBlockState state;
		try {
			state = block.getStateFromMeta(meta);
			// Blocks with fewer variants than expected fall back to another state for an unknown meta
			if (block.getMetaFromState(state) != meta || block.hasTileEntity(state) || state.getMaterial() != Material.ROCK
					|| !state.isFullCube() || !TAKEN.add(state)) {
				return false;
			}
		} catch (RuntimeException e) {
			DivergentUnderground.logger.warn("Can't make a hard version of " + name + ":" + meta, e);
			return false;
		}

		if (!hasRoom(registry)) {
			noRoom++;
			return false;
		}

		ResourceLocation id = block.getRegistryName();
		Item ore = metal == null ? null : ModItems.makeSharedOre(id.getNamespace(), metal);
		BlockHardVariant variant = new BlockHardVariant(state, type, host);
		String path = id.getPath().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
		// This name is already in people's worlds
		String hard = name.equals("basemetals:copper_ore") ? "basemetals_hard_copper_ore"
				: id.getNamespace() + "_hard_" + path + (usedMetas(block).size() > 1 ? "_" + meta : "");
		ModBlocks.simply(variant, hard);
		registry.register(variant);

		VARIANTS.put(variant, ore);
		if (host != null) {
			HOST_ROCKS.put(variant, host);
		}
		if (metal != null) {
			METALS.put(variant, metal);
		}
		return true;
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void registerBlocks(RegistryEvent.Register<Block> event) {
		TAKEN.addAll(Arrays.asList(Blocks.AIR.getDefaultState()));
		for (BlockHardStone hard : ModBlocks.hardStones) {
			TAKEN.add(hard.getAlias());
		}
		addKnown(event.getRegistry());
		addConfigured(event.getRegistry());
		addGenerated(event.getRegistry());
		if (noRoom > 0) {
			DivergentUnderground.logger.warn("{} blocks from other mods keep their normal hardness: there are too few block IDs left. A mod that extends block IDs makes room for them", noRoom);
		}
		if (!VARIANTS.isEmpty()) {
			DivergentUnderground.logger.info("Added hard versions of {} blocks from other mods", VARIANTS.size());
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void registerItems(RegistryEvent.Register<Item> event) {
		for (Map.Entry<BlockHardVariant, Item> entry : VARIANTS.entrySet()) {
			event.getRegistry().register(new ItemHardVariant(entry.getKey()));
			if (entry.getValue() != null) {
				event.getRegistry().register(entry.getValue());
				String metal = METALS.get(entry.getKey());
				DivergentUnderground.doDicts(CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.UPPER_CAMEL, metal), entry.getValue(), entry.getKey());
			}
		}
	}

	public static void init() {
		for (Map.Entry<BlockHardVariant, Item> entry : VARIANTS.entrySet()) {
			IBlockState alias = entry.getKey().getAlias();
			int meta = alias.getBlock().getMetaFromState(alias);
			if (entry.getValue() != null) {
				OreRegistry.addOre(alias.getBlock(), meta, entry.getValue());
				RockRegistry.addRock(alias.getBlock(), meta, HOST_ROCKS.get(entry.getKey()));
			}
		}
	}

	/** Runs once every other mod has set up its recipes and ore dictionary names, to pick up both. */
	public static void postInit() {
		for (Map.Entry<BlockHardVariant, Item> entry : VARIANTS.entrySet()) {
			ItemStack alias = entry.getKey().getAliasStack();
			if (alias.isEmpty()) {
				continue;
			}
			ItemStack hard = new ItemStack(entry.getKey());
			Set<String> present = new HashSet<>();
			for (int id : OreDictionary.getOreIDs(hard)) {
				present.add(OreDictionary.getOreName(id));
			}
			for (int id : OreDictionary.getOreIDs(alias)) {
				if (present.add(OreDictionary.getOreName(id))) {
					OreDictionary.registerOre(OreDictionary.getOreName(id), hard);
				}
			}

			if (entry.getValue() != null) {
				FurnaceRecipes furnace = FurnaceRecipes.instance();
				ItemStack ore = new ItemStack(entry.getValue());
				ItemStack result = furnace.getSmeltingResult(alias);
				if (!result.isEmpty() && furnace.getSmeltingResult(ore).isEmpty()) {
					GameRegistry.addSmelting(ore, result.copy(), furnace.getSmeltingExperience(result));
				}
			}
		}
	}

	/** Mods that turn stone into their own strata one whole chunk at a time. */
	public static boolean hasStrataMod() {
		return Loader.isModLoaded("undergroundbiomes") || Loader.isModLoaded("mineralogy");
	}
}

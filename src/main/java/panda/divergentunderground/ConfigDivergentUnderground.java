package panda.divergentunderground;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Configuration;
import panda.divergentunderground.common.blocks.BlockHardStone;



public class ConfigDivergentUnderground {
	
	public static float hardnessZeroSD;
	public static float hardnessOneSD;
	public static float hardnessTwoSD;
	public static float hardnessThreeSD;
	public static boolean doHardnessSlowdown;
	public static boolean balanceMetallurgy;
	public static boolean doCompression;
	public static boolean doUpdateSound;
	public static boolean addVanillaOreRockSmelting;
	public static boolean doGemDrops;
	public static boolean enableFossils;
	public static int fossilTries;
	
	public static int colorHardnessZero;
	public static int colorHardnessOne;
	public static int colorHardnessTwo;
	public static int colorHardnessThree;
	public static int boulderTries;
	protected static boolean hideHardVariants;
	public static boolean enableBoulders;
	public static boolean doChiselXP;
	
	public static boolean hardenOres;
	public static String[] hardenBlacklist;
	public static String[] extraHardBlocks;
	public static int maxVariantOres;
	
	private static final String MINING ="mining";
	private static final String COMPAT ="compatibility";
	public static boolean shouldHarden(BlockHardStone hard) {
		if (hard.isOre() && !hardenOres) {
			return false;
		}
		IBlockState alias = hard.getAlias();
		ResourceLocation name = alias.getBlock().getRegistryName();
		for (String entry : hardenBlacklist) {
			String blocked = entry.trim();
			if (blocked.equals(name.getNamespace()) || blocked.equals(name.toString())
					|| blocked.equals(name + ":" + alias.getBlock().getMetaFromState(alias))) {
				return false;
			}
		}
		return true;
	}
	
	private ConfigDivergentUnderground(){DivergentUnderground.logger.info("Loading Config");}
	
	public static void load(Configuration config) {
		config.load();
		
		doHardnessSlowdown = config.getBoolean("DoHardnessSlowdown", MINING, true, "Whether different hardness blocks slow down mining or not. Overrides other config options");
		hardnessZeroSD = config.getFloat("ReductionHardness0", MINING, 0, 0, 32767, "How many times harder to mine a hardness level 0 rock will be");
		hardnessOneSD = config.getFloat("ReductionHardness1", MINING, 1.5f, 0, 32767, "How many times harder to mine a hardness level 1 rock will be");
		hardnessTwoSD = config.getFloat("ReductionHardness2", MINING, 3.0f, 0, 32767, "How many times harder to mine a hardness level 2 rock will be");
		hardnessThreeSD = config.getFloat("ReductionHardness3", MINING, 5.0f, 0, 32767, "How many times harder to mine a hardness level 3 rock will be");
		balanceMetallurgy = config.getBoolean("BalanceMetallurgyOres", MINING, true, "Whether the hard ores of Metallurgy keep the mining level that mod gives them at any depth, with a hardness that goes up with that level. If false they use its original hardness, and deeper ores need a better pickaxe");
		doCompression = config.getBoolean("DoRockCompression", MINING, false, "Determines if stone should change hardness based on it's surroundings on random ticks");
		doUpdateSound  = config.getBoolean("DoUpdateSound", MINING, true, "Whether or not to play a sound when blocks are compressed or decompressed");
		addVanillaOreRockSmelting = config.getBoolean("addVanillaOreRockSmelting", MINING, true, "Whether or not to add smelting recipes for iron and gold rocks");
		doGemDrops = config.getBoolean("DoUncutGemDrops", MINING, true, "Enable to drop uncut gems");
		doChiselXP = config.getBoolean("doChiselXP", MINING, true, "Disable to stop xp from gem cutting");
		colorHardnessZero = Integer.decode(config.getString("ColorMultiplierHardnessZero", MINING, "0xFFFFFF", ""));
		colorHardnessOne = Integer.decode(config.getString("ColorMultiplierHardnessOne", MINING, "0xE5DBD7", ""));
		colorHardnessTwo = Integer.decode(config.getString("ColorMultiplierHardnessTwo", MINING, "0xBFB6B3", ""));
		colorHardnessThree = Integer.decode(config.getString("ColorMultiplierHardnessThree", MINING, "0xA59E9B", ""));
		
		enableBoulders = config.getBoolean("GenerateBoulders", MINING, true, "Whether or not to generate boulders");
		enableFossils = config.getBoolean("GenerateFossils", MINING, true, "Whether or not to generate fossils");
		fossilTries = config.getInt("FossilTries", MINING, 2, 1, 32767, "How many times the fossil generator should try to generate. Increase if you don't see any"); 
		boulderTries= config.getInt("BoulderTries", MINING, 2, 1, 32767, "How many times the boulder generator should try to generate. Increase if you don't see any"); 
		
		hideHardVariants = config.getBoolean("hideHardVariants", MINING, true, "Will hide hard stone block variants from the creative inventory, if enabled ");
		
		hardenOres = config.getBoolean("HardenOres", COMPAT, true, "Whether ores are turned into their hard versions as the world generates. Disable to leave every ore exactly as the mod that adds it (or an ore generation mod) placed it");
		hardenBlacklist = config.getStringList("HardenBlacklist", COMPAT, new String[0], "Blocks that are never turned into hard versions as the world generates. One per line: modid, modid:block or modid:block:meta");
		extraHardBlocks = config.getStringList("ExtraHardBlocks", COMPAT, new String[0], "More blocks to add hard versions of. One per line: modid:block or modid:block:meta. They keep their own look and drops. Must be the same on the server and its clients");
		maxVariantOres = config.getInt("MaxVariantOres", COMPAT, 512, 0, 32767, "How many hard versions to add for ores generated for each type of stone (Underground Biomes, Ore Stone Variants, Dense Metals). Each uses a block ID: lower this if you run out, 0 to disable. Must be the same on the server and its clients");
		if (config.hasChanged()) config.save();

	}
	
	

}

package panda.divergentunderground;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.common.collect.Sets;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLInterModComms;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;
import panda.divergentunderground.common.blocks.BlockHardStone;
import panda.divergentunderground.common.eventhandler.EventsHandler;
import panda.divergentunderground.common.world.FeatureGenerator;
import panda.divergentunderground.common.world.StoneGenerator;
import panda.divergentunderground.experimental.CompatibilityPlugin;
import panda.divergentunderground.experimental.ICompatibilityPlugin;
import panda.divergentunderground.init.ModBlocks;
import panda.divergentunderground.init.ModItems;
import panda.divergentunderground.init.ModRecipes;
import panda.divergentunderground.integration.HardVariants;
import panda.divergentunderground.proxy.CommonProxy;
import panda.divergentunderground.registries.GemRegistry;
import panda.divergentunderground.registries.OreRegistry;
import panda.divergentunderground.registries.RockRegistry;
import net.minecraftforge.common.config.Configuration;


@Mod(modid = DivergentUnderground.MODID, name = DivergentUnderground.NAME, version = DivergentUnderground.VERSION,
dependencies = "after:biomesoplenty;after:thermalfoundation;after:cofhworld;after:thermalexpansion;after:ic2;after:mekanism;after:forestry;after:immersiveengineering;after:quark;after:basemetals;after:thaumcraft;after:basemetals;after:chisel;after:tconstruct;after:geolosys;after:techreborn;after:iceandfire;after:embers;after:densemetals;after:osv;after:undergroundbiomes;after:mineralogy;after:metallurgy;")
public class DivergentUnderground {
	public static final String MODID = "divergentunderground";
	public static final String VERSION = "0.66.0";
	public static final String NAME = "Divergent Underground";
	public static SimpleNetworkWrapper wrapper;
	
	@Mod.Instance(MODID)
	public static DivergentUnderground instance;

	@SidedProxy(clientSide = "panda.divergentunderground.proxy.ClientProxy", serverSide = "panda.divergentunderground.proxy.ServerProxy")
	public static CommonProxy proxy;
	public static final Logger logger = LogManager.getLogger(MODID);
	public Configuration config;
	private static final StoneGenerator STONE_GENERATOR = new StoneGenerator();
	
	public static final Set<ICompatibilityPlugin> COMPAT_PLUGINS = Sets.newHashSet();
	
	@EventHandler
	public void preinit(FMLPreInitializationEvent event){
		COMPAT_PLUGINS.addAll(CompatibilityPlugin.Gather.gather(event.getAsmData()));
		config = new Configuration(event.getSuggestedConfigurationFile());
		ConfigDivergentUnderground.load(config);
		
		GameRegistry.registerWorldGenerator(STONE_GENERATOR, Integer.MAX_VALUE);
		MinecraftForge.EVENT_BUS.register(new EventsHandler());
		MinecraftForge.EVENT_BUS.register(new HardVariants());
		
		forEachPlugin(ICompatibilityPlugin::preInit);
	}
	
	@EventHandler
	public void init(FMLInitializationEvent event){
		RockRegistry.initRocks();
		OreRegistry.initOres();
		GemRegistry.initGems();
		ModRecipes.register();

		proxy.registerColorHandlers();
		proxy.registerOreDicts();
		
		GameRegistry.registerWorldGenerator(new FeatureGenerator(), 3);
		
		
		HardVariants.init();
		if (Loader.isModLoaded("chisel")) {
			registerChiselVariations();
		}
		forEachPlugin(ICompatibilityPlugin::init);
	}
	
	@EventHandler
	public void postInit(FMLPostInitializationEvent event){
		HardVariants.postInit();
		forEachPlugin(ICompatibilityPlugin::postInit);
	}
	
	@EventHandler
	public void loadComplete(FMLLoadCompleteEvent event){
		// Other mods ask to generate last too, and ties are settled at random. Anything that places ores or
		// strata must come before the stone goes hard, or it won't find any stone to replace.
		Map<IWorldGenerator, Integer> weights = ReflectionHelper.getPrivateValue(GameRegistry.class, null, "worldGeneratorIndex");
		for (Map.Entry<IWorldGenerator, Integer> entry : weights.entrySet()) {
			if (entry.getKey() != STONE_GENERATOR && entry.getValue() == Integer.MAX_VALUE) {
				entry.setValue(Integer.MAX_VALUE - 1);
			}
		}
		ReflectionHelper.setPrivateValue(GameRegistry.class, null, null, "sortedGeneratorList");
	}
	
	/** One mod changing under us should cost the support for that mod, not the whole game. */
	private static void forEachPlugin(Consumer<ICompatibilityPlugin> step){
		for (Iterator<ICompatibilityPlugin> plugins = COMPAT_PLUGINS.iterator(); plugins.hasNext();) {
			ICompatibilityPlugin plugin = plugins.next();
			try {
				step.accept(plugin);
			} catch (Exception | LinkageError e) {
				logger.error("Something went wrong in " + plugin.getClass().getSimpleName() + ", support for that mod will be incomplete", e);
				plugins.remove();
			}
		}
	}
	
	private static void registerChiselVariations(){
		addChiselVariation("stonebrick", ModBlocks.HARD_STONE);
		addChiselVariation("granite", ModBlocks.HARD_GRANITE);
		addChiselVariation("diorite", ModBlocks.HARD_DIORITE);
		addChiselVariation("andesite", ModBlocks.HARD_ANDESITE);
		addChiselVariation("cobblestone", ModBlocks.GRANITE_COBBLE);
		addChiselVariation("cobblestone", ModBlocks.DIORITE_COBBLE);
		addChiselVariation("cobblestone", ModBlocks.ANDESITE_COBBLE);
	}
	
	private static void addChiselVariation(String group, Block block){
		// One for each hardness, so that blocks can be chiseled in the world too. They all share one item
		for (int meta = 0; meta < block.getBlockState().getValidStates().size(); meta++) {
			NBTTagCompound message = new NBTTagCompound();
			message.setString("group", group);
			message.setTag("stack", new ItemStack(block).writeToNBT(new NBTTagCompound()));
			message.setString("block", block.getRegistryName().toString());
			message.setInteger("meta", meta);
			FMLInterModComms.sendMessage("chisel", "add_variation", message);
		}
	}
	
	public static final CreativeTabs Tab = new CreativeTabs(DivergentUnderground.MODID) {
		@Override
		public ItemStack createIcon() {
			return new ItemStack(ModItems.ORE_IRON);
		}
		
		@Override
		@SideOnly(Side.CLIENT)
		//Just for you, CellMembrane
	    public void displayAllRelevantItems(NonNullList<ItemStack> list)
	    {
	        for (Item item : Item.REGISTRY)
	        {
	        	if(!(Block.getBlockFromItem(item) instanceof BlockHardStone && ConfigDivergentUnderground.hideHardVariants)){
	        		item.getSubItems(this, list);
	        	}
	        }
	    }
	};
	
	public static void doDicts(String type,Item ore, Block block){
		OreDictionary.registerOre("ore"+type, block);
		OreDictionary.registerOre("ore"+type, ore);
		OreDictionary.registerOre("rockOre"+type,ore);
	}
}
package panda.divergentunderground.proxy;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.client.renderer.color.BlockColors;
import net.minecraft.client.renderer.color.IBlockColor;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import panda.divergentunderground.DivergentUnderground;
import panda.divergentunderground.common.blocks.BlockHardStone;
import panda.divergentunderground.common.blocks.BlockHardVariant;
import panda.divergentunderground.common.items.ItemHardVariant;
import panda.divergentunderground.init.ModBlocks;
import panda.divergentunderground.init.ModItems;
import panda.divergentunderground.integration.HardVariants;

@Mod.EventBusSubscriber(Side.CLIENT)
public class ClientProxy extends CommonProxy {

	private static final ResourceLocation HARD_VARIANT = new ResourceLocation(DivergentUnderground.MODID, "hard_variant");

	@SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
		registerItemModel(ModItems.ROCK_STONE);
		registerItemModel(ModItems.ROCK_ANDESITE);
		registerItemModel(ModItems.ROCK_DIORITE);
		registerItemModel(ModItems.ROCK_GRANITE);
		registerItemModel(ModItems.ROCK_SANDSTONE);
		registerItemModel(ModItems.ROCK_RED_SANDSTONE);
		registerItemModel(ModItems.ROCK_NETHERRACK);
		registerItemModel(ModItems.ROCK_ENDSTONE);
		registerItemModel(ModItems.ORE_GOLD);
		registerItemModel(ModItems.ORE_IRON);
		registerItemModel(ModItems.UNCUT_DIAMOND);
		registerItemModel(ModItems.UNCUT_EMERALD);
		registerItemModel(ModItems.CHISEL);
		registerBlockModel(ModBlocks.HARD_STONE);
		registerBlockModel(ModBlocks.HARD_GRANITE);
		registerBlockModel(ModBlocks.HARD_DIORITE);
		registerBlockModel(ModBlocks.HARD_ANDESITE);
		registerBlockModel(ModBlocks.HARD_IRON);
		registerBlockModel(ModBlocks.HARD_GOLD);
		registerBlockModel(ModBlocks.HARD_COAL);
		registerBlockModel(ModBlocks.HARD_DIAMOND);
		registerBlockModel(ModBlocks.HARD_EMERALD);
		registerBlockModel(ModBlocks.HARD_LAPIS);
		registerBlockModel(ModBlocks.HARD_REDSTONE);
		registerBlockModel(ModBlocks.ANDESITE_COBBLE);
		registerBlockModel(ModBlocks.DIORITE_COBBLE);
		registerBlockModel(ModBlocks.GRANITE_COBBLE);
		registerBlockModel(ModBlocks.FOSSIL);
		registerBlockModel(ModBlocks.BOULDER);

		for(BlockHardVariant variant : HardVariants.all()){
			ModelLoader.setCustomStateMapper(variant, new StateMapperBase() {
				@Override
				protected ModelResourceLocation getModelResourceLocation(IBlockState state) {
					return new ModelResourceLocation(HARD_VARIANT, getPropertyString(state.getProperties()));
				}
			});
			ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(variant), 0, new ModelResourceLocation(HARD_VARIANT, "inventory"));
			if(HardVariants.getOreItem(variant) != null){
				registerItemModel(HardVariants.getOreItem(variant));
			}
		}
	}
	
	@SubscribeEvent
	public static void bakeModels(ModelBakeEvent event) {
		for(String state : new String[]{"hardness=0", "hardness=1", "hardness=2", "hardness=3", "inventory"}){
			ModelResourceLocation location = new ModelResourceLocation(HARD_VARIANT, state);
			IBakedModel model = event.getModelRegistry().getObject(location);
			if(model != null){
				event.getModelRegistry().putObject(location, new HardVariantModel(model));
			}
		}
	}
	
	@Override
	public void registerColorHandlers() {
			Minecraft.getMinecraft().getBlockColors().registerBlockColorHandler(new IBlockColor()
	        {
	            public int colorMultiplier(IBlockState state, @Nullable IBlockAccess worldIn, @Nullable BlockPos pos, int tintIndex)
	            {
	                return worldIn != null && pos != null ? BlockHardStone.getStoneColor(state) : 0xFFFFFFF;
	            }
	        }, ModBlocks.hardStones.stream().filter(block -> !(block instanceof BlockHardVariant)).toArray(Block[]::new));		
			
			Minecraft.getMinecraft().getBlockColors().registerBlockColorHandler(new IBlockColor()
	        {
	            public int colorMultiplier(IBlockState state, @Nullable IBlockAccess worldIn, @Nullable BlockPos pos, int tintIndex)
	            {
	                return worldIn != null && pos != null ? BlockHardStone.getStoneColor(state) : 0xFFFFFFF;
	            }
	        }, ModBlocks.BOULDER);		
			
			if(HardVariants.all().isEmpty()){
				return;
			}
			
			// Some mods colour their ores this way: keep that, and darken it by the hardness
			BlockColors blockColors = Minecraft.getMinecraft().getBlockColors();
			blockColors.registerBlockColorHandler((state, world, pos, tint) -> {
				int depth = world != null && pos != null ? BlockHardStone.getStoneColor(state) : 0xFFFFFF;
				if(tint == HardVariantModel.UNTINTED){
					return depth;
				}
				int own = blockColors.colorMultiplier(((BlockHardVariant)state.getBlock()).getAlias(), world, pos, tint);
				return own == -1 ? depth : multiply(own, depth);
			}, HardVariants.all().toArray(new Block[0]));
			
			Minecraft.getMinecraft().getItemColors().registerItemColorHandler((stack, tint) ->
				Minecraft.getMinecraft().getItemColors().colorMultiplier(((ItemHardVariant)stack.getItem()).getVariant().getAliasStack(), tint),
				HardVariants.all().toArray(new Block[0]));
	}
	
	private static int multiply(int a, int b) {
		int red = (a >> 16 & 255) * (b >> 16 & 255) / 255;
		int green = (a >> 8 & 255) * (b >> 8 & 255) / 255;
		int blue = (a & 255) * (b & 255) / 255;
		return red << 16 | green << 8 | blue;
	}

	public static void registerBlockModel(Block block) {
		registerItemModel(Item.getItemFromBlock(block));
	}

	public static void registerItemModel(Item item) {
		ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
	}
}

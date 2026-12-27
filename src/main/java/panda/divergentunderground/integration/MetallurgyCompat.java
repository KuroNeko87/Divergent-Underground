package panda.divergentunderground.integration;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent.HarvestDropsEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;
import panda.divergentunderground.DivergentUnderground;
import panda.divergentunderground.common.blocks.BlockHardStone;
import panda.divergentunderground.experimental.CompatibilityPlugin;
import panda.divergentunderground.experimental.ICompatibilityPlugin;

/**
 * The ores themselves are in HardVariants. This is for the parts of Metallurgy that look for its own ore blocks:
 * the ore tier advancements, and the effects of some of its pickaxes and armor.
 * By reflection, so that it is not needed to build this mod.
 */
@CompatibilityPlugin("metallurgy")
public class MetallurgyCompat implements ICompatibilityPlugin {

	private static final String PACKAGE = "it.hurts.metallurgy_reforged.";
	private static final int ARMOR_RADIUS = 4;

	private Object[] pickaxeEffects;
	private Method[] pickaxeHandlers;
	private Object tierTrigger;
	private Method trigger;
	private Constructor<?> tierInstance;
	private Object armorEffect;
	private Method armorLevel;

	/** Rocks taken out of the drops while the effects of the tool are worked out. */
	private final Map<HarvestDropsEvent, List<ItemStack>> rocks = Collections.synchronizedMap(new IdentityHashMap<>());

	@Override
	public void postInit() {
		// This part needs nothing from Metallurgy, so it works whatever its version
		MinecraftForge.EVENT_BUS.register(new Rocks());

		try {
			Class<?> effects = Class.forName(PACKAGE + "effect.MetallurgyEffects");
			pickaxeEffects = new Object[] {
					effects.getField("SHADOW_IRON_PICKAXE_EFFECT").get(null),
					effects.getField("ANGMALLEN_PICKAXE_EFFECT").get(null),
					effects.getField("MITHRIL_PICKAXE_EFFECT").get(null) };
			pickaxeHandlers = new Method[] {
					pickaxeEffects[0].getClass().getMethod("harvestShadowIron", HarvestDropsEvent.class),
					pickaxeEffects[1].getClass().getMethod("transmuteOre", HarvestDropsEvent.class),
					pickaxeEffects[2].getClass().getMethod("multiplyOres", HarvestDropsEvent.class) };

			armorEffect = effects.getField("ANGMALLEN_ARMOR_EFFECT").get(null);
			armorLevel = armorEffect.getClass().getMethod("getLevel", EntityLivingBase.class);

			tierTrigger = Class.forName(PACKAGE + "advancement.ModAdvancements$Triggers").getField("BREAK_ORE_TIER").get(null);
			Class<?> instance = Class.forName(PACKAGE + "advancement.trigger.HarvestLevelTrigger$Instance");
			tierInstance = instance.getConstructor(int.class);
			for (Method method : tierTrigger.getClass().getMethods()) {
				if (method.getName().equals("trigger") && method.getParameterCount() == 2) {
					trigger = method;
				}
			}
			if (trigger == null) {
				throw new NoSuchMethodException("trigger");
			}
			MinecraftForge.EVENT_BUS.register(this);
		} catch (ReflectiveOperationException e) {
			DivergentUnderground.logger.warn("This version of Metallurgy is not supported: hard ores won't count for its advancements and tool effects", e);
		}
	}

	private static boolean isMetallurgyOre(Block block) {
		return block instanceof BlockHardStone && ((BlockHardStone) block).isOre()
				&& ((BlockHardStone) block).getAlias().getBlock().getRegistryName().getNamespace().equals("metallurgy");
	}

	private void failed(ReflectiveOperationException e) {
		MinecraftForge.EVENT_BUS.unregister(this);
		DivergentUnderground.logger.error("Something went wrong in Metallurgy, hard ores won't count for its advancements and tool effects any more", e);
	}

	/** Shows Metallurgy the ore it expects. The list of drops is the same one, so what it changes stays changed. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onHarvest(HarvestDropsEvent event) {
		EntityPlayer player = event.getHarvester();
		if (player == null || event.getWorld().isRemote || !isMetallurgyOre(event.getState().getBlock())) {
			return;
		}
		IBlockState alias = ((BlockHardStone) event.getState().getBlock()).getAlias();
		HarvestDropsEvent normal = new HarvestDropsEvent(event.getWorld(), event.getPos(), alias, event.getFortuneLevel(),
				event.getDropChance(), event.getDrops(), player, event.isSilkTouching());
		try {
			if (player instanceof EntityPlayerMP) {
				trigger.invoke(tierTrigger, player, tierInstance.newInstance(alias.getBlock().getHarvestLevel(alias)));
			}
			for (int i = 0; i < pickaxeEffects.length; i++) {
				if (!event.getDrops().isEmpty()) {
					pickaxeHandlers[i].invoke(pickaxeEffects[i], normal);
				}
			}
		} catch (ReflectiveOperationException e) {
			failed(e);
		}
	}

	/** Angmallen armor rings when there is a rare ore nearby. */
	@SubscribeEvent
	public void onPlayerTick(PlayerTickEvent event) {
		EntityPlayer player = event.player;
		if (!player.world.isRemote || player.ticksExisted % 20 != 0) {
			return;
		}
		try {
			int level = (Integer) armorLevel.invoke(armorEffect, player);
			if (level <= 0 || player.getRNG().nextFloat() >= level * 0.1F) {
				return;
			}
		} catch (ReflectiveOperationException e) {
			failed(e);
			return;
		}

		BlockPos center = player.getPosition();
		BlockPos nearest = null;
		for (BlockPos pos : BlockPos.getAllInBox(center.add(-ARMOR_RADIUS, -ARMOR_RADIUS, -ARMOR_RADIUS),
				center.add(ARMOR_RADIUS - 1, ARMOR_RADIUS - 1, ARMOR_RADIUS - 1))) {
			Block block = player.world.getBlockState(pos).getBlock();
			if (isMetallurgyOre(block) && (nearest == null || pos.distanceSq(center) < nearest.distanceSq(center))) {
				IBlockState alias = ((BlockHardStone) block).getAlias();
				// Depth makes any ore harder to mine, but not any rarer
				if (alias.getBlock().getHarvestLevel(alias) > 3) {
					nearest = pos;
				}
			}
		}
		if (nearest != null) {
			player.world.playSound(nearest.getX(), nearest.getY(), nearest.getZ(), SoundEvents.BLOCK_NOTE_BELL, SoundCategory.PLAYERS, 0.75F, 1.0F, true);
		}
	}

	/**
	 * Oureclase pickaxes turn ores into dust, but give up halfway on finding a drop that is not an ore, which would
	 * lose the ore. So keep the rocks aside, for the ores of any mod, until every tool has had its turn.
	 */
	public class Rocks {

		@SubscribeEvent(priority = EventPriority.HIGHEST)
		public void takeRocks(HarvestDropsEvent event) {
			Block block = event.getState().getBlock();
			if (event.getHarvester() == null || !(block instanceof BlockHardStone) || !((BlockHardStone) block).isOre()) {
				return;
			}
			Item rock = block.getItemDropped(event.getState(), event.getWorld().rand, event.getFortuneLevel());
			if (rock == Items.AIR) {
				return;
			}
			List<ItemStack> taken = new ArrayList<>();
			for (ItemStack stack : event.getDrops()) {
				if (stack.getItem() == rock) {
					taken.add(stack);
				}
			}
			if (!taken.isEmpty() && taken.size() < event.getDrops().size()) {
				event.getDrops().removeAll(taken);
				rocks.put(event, taken);
			}
		}

		@SubscribeEvent(priority = EventPriority.LOWEST)
		public void returnRocks(HarvestDropsEvent event) {
			List<ItemStack> taken = rocks.remove(event);
			if (taken != null) {
				event.getDrops().addAll(taken);
			}
		}
	}
}

package panda.divergentunderground.common.items;

import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import panda.divergentunderground.common.blocks.BlockHardVariant;

/** Named after the block it stands in for, so no language entries are needed. */
public class ItemHardVariant extends ItemBlock {

	public ItemHardVariant(BlockHardVariant block) {
		super(block);
		this.setRegistryName(block.getRegistryName());
	}

	public BlockHardVariant getVariant() {
		return (BlockHardVariant) this.block;
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		return this.block.getLocalizedName();
	}
}

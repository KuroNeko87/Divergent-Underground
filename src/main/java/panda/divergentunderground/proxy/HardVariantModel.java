package panda.divergentunderground.proxy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import panda.divergentunderground.common.blocks.BlockHardVariant;
import panda.divergentunderground.common.items.ItemHardVariant;

/** One model shared by every BlockHardVariant: draws the block it stands in for, darkened by hardness. */
public class HardVariantModel implements IBakedModel {

	/** Marks faces that had no tint, so that the colour handler knows to only apply the hardness. */
	public static final int UNTINTED = 0x4455;

	private final IBakedModel fallback;

	public HardVariantModel(IBakedModel fallback) {
		this.fallback = fallback;
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
		if (state == null || !(state.getBlock() instanceof BlockHardVariant)) {
			return fallback.getQuads(state, side, rand);
		}
		IBlockState alias = ((BlockHardVariant) state.getBlock()).getAlias();
		IBakedModel model = Minecraft.getMinecraft().getBlockRendererDispatcher().getModelForState(alias);
		List<BakedQuad> tinted = new ArrayList<>();
		for (BakedQuad quad : model.getQuads(alias, side, rand)) {
			tinted.add(quad.hasTintIndex() ? quad : new BakedQuad(quad.getVertexData(), UNTINTED, quad.getFace(),
					quad.getSprite(), quad.shouldApplyDiffuseLighting(), quad.getFormat()));
		}
		return tinted;
	}

	@Override
	public boolean isAmbientOcclusion() {
		return true;
	}

	@Override
	public boolean isGui3d() {
		return true;
	}

	@Override
	public boolean isBuiltInRenderer() {
		return false;
	}

	@Override
	public TextureAtlasSprite getParticleTexture() {
		return fallback.getParticleTexture();
	}

	@Override
	public ItemCameraTransforms getItemCameraTransforms() {
		return fallback.getItemCameraTransforms();
	}

	@Override
	public ItemOverrideList getOverrides() {
		return new ItemOverrideList(Collections.emptyList()) {
			@Override
			public IBakedModel handleItemState(IBakedModel original, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity) {
				if (!(stack.getItem() instanceof ItemHardVariant)) {
					return fallback;
				}
				ItemStack alias = ((ItemHardVariant) stack.getItem()).getVariant().getAliasStack();
				if (alias.isEmpty()) {
					return fallback;
				}
				return Minecraft.getMinecraft().getRenderItem().getItemModelWithOverrides(alias, world, entity);
			}
		};
	}
}

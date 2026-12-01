package shipwrights.neogenesis.client;

import net.minecraft.resources.ResourceLocation;

import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import shipwrights.neogenesis.NeoGenesisMod;
import shipwrights.neogenesis.content.fluid.GenesisFluids;

public class GenesisFluidClientExtensions {

    private static final ResourceLocation STILL_RL = ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "block/miasma_still");
    private static final ResourceLocation FLOWING_RL = ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "block/miasma_flow");
    private static final ResourceLocation OVERLAY_RL = ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "block/miasma_overlay");

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_RL;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_RL;
            }

            @Override
            public ResourceLocation getOverlayTexture() {
                return OVERLAY_RL;
            }

            @Override
            public int getTintColor() {
                return 0xCC8B9A32;
            }
        }, GenesisFluids.MIASMA_FLUID_TYPE.get());
    }
}
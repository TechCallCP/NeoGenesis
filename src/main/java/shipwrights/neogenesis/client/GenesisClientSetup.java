package shipwrights.neogenesis.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;

import org.jetbrains.annotations.NotNull;

import shipwrights.neogenesis.NeoGenesisMod;
import shipwrights.neogenesis.client.blockentityRenderer.NavProjectorBlockEntityRenderer;
import shipwrights.neogenesis.client.blockentityRenderer.RadarDisplayBlockEntityRenderer;
import shipwrights.neogenesis.client.blockentityRenderer.VoidCoreBlockEntityRenderer;
import shipwrights.neogenesis.client.blockentityRenderer.VoidEngineInterfaceBlockEntityRenderer;
import shipwrights.neogenesis.content.block.GenesisBlocks;
import shipwrights.neogenesis.content.blockentity.GenesisBlockEntities;
import shipwrights.neogenesis.content.particle.GenesisParticles;
import shipwrights.neogenesis.content.particle.VerditeParticle;
import shipwrights.neogenesis.content.particle.ZapBubbleParticle;

@Mod(value = NeoGenesisMod.MOD_ID, dist = Dist.CLIENT)
public class GenesisClientSetup {

    public GenesisClientSetup(IEventBus modEventBus) {
        modEventBus.addListener(GenesisClientSetup::onClientSetup);
        modEventBus.addListener(GenesisClientSetup::onRegisterMenuScreens);
        modEventBus.addListener(GenesisClientSetup::onRegisterReloadListeners);
        modEventBus.addListener(GenesisClientSetup::registerParticleProvider);
        modEventBus.addListener(GenesisClientSetup::registerDimensionEffects);
        modEventBus.addListener(GenesisFluidClientExtensions::registerClientExtensions);
        NeoForge.EVENT_BUS.addListener(ClientPacketHandlers::onClientPacket);
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            BlockEntityRenderers.register(GenesisBlockEntities.NAV_PROJECTOR.get(), NavProjectorBlockEntityRenderer::new);
            BlockEntityRenderers.register(GenesisBlockEntities.RADAR_DISPLAY.get(), RadarDisplayBlockEntityRenderer::new);
            BlockEntityRenderers.register(GenesisBlockEntities.VOID_CORE.get(), VoidCoreBlockEntityRenderer::new);
            BlockEntityRenderers.register(GenesisBlockEntities.VOID_ENGINE_INTERFACE.get(), VoidEngineInterfaceBlockEntityRenderer::new);
        });
    }

    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(GenesisBlocks.TULCITE_CATALYZER_CONTAINER.get(), TulciteCatalyzerScreen::new);
    }

    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new SimplePreparableReloadListener<Void>() {
            @Override
            protected @NotNull Void prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
                return null;
            }

            @Override
            protected void apply(@NotNull Void object, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
                ShaderRegistry.clearTexturedPlanetRenderTypes();
                NeoGenesisMod.LOGGER.debug("Cleared planet texture caches");
            }
        });
    }

    public static void registerParticleProvider(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(GenesisParticles.ZAP_BUBBLE_PARTICLES.get(), ZapBubbleParticle.Provider::new);
        event.registerSpriteSet(GenesisParticles.VERDITE_PARTICLES.get(), VerditeParticle.Provider::new);
    }

    public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(NeoGenesisMod.SPACE_DIM, new SpaceDimensionEffects());
        event.register(NeoGenesisMod.WORMHOLE_DIM, new WormholeDimensionEffects());
        event.register(NeoGenesisMod.GENERIC_PLANET_ID, new PlanetDimensionEffects());
    }
}
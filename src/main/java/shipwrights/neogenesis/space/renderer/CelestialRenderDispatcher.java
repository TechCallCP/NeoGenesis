package shipwrights.neogenesis.space.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import org.joml.Vector3d;
import org.joml.Vector3dc;

import shipwrights.neogenesis.NeoGenesisMod;
import shipwrights.neogenesis.config.NeoGenesisClientConfig;
import shipwrights.neogenesis.space.Celestial;
import shipwrights.neogenesis.space.VantagePoint;
import shipwrights.neogenesis.space.type.CelestialType;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@EventBusSubscriber(modid = NeoGenesisMod.MOD_ID, value = Dist.CLIENT)
public class CelestialRenderDispatcher {

    private static Boolean oculusLoaded = null;
    private static final Map<ResourceLocation, Supplier<CelestialRenderer>> RENDERER_FACTORIES = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, CelestialRenderer> RENDERERS = new ConcurrentHashMap<>();

    static {
        registerRenderer(ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "star"), StarRenderer::new);
        registerRenderer(ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "body"), PlanetRenderer::new);
        registerRenderer(ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "blackhole"), BlackholeRenderer::new);
    }

    public static void registerRenderer(ResourceLocation typeId, Supplier<CelestialRenderer> rendererFactory) {
        RENDERER_FACTORIES.put(typeId, rendererFactory);
        RENDERERS.remove(typeId);
    }

    private static CelestialRenderer getRenderer(CelestialType type) {
        return RENDERERS.computeIfAbsent(type.getID(), id -> {
            Supplier<CelestialRenderer> rendererFactory = RENDERER_FACTORIES.get(id);
            return rendererFactory == null ? null : rendererFactory.get();
        });
    }

    private static boolean isOculusLoaded() {
        if (oculusLoaded == null) oculusLoaded = ModList.get().isLoaded("oculus");
        return oculusLoaded;
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;

        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;

        if (level == null) {
            return;
        }

        Registry<Celestial> registry = NeoGenesisMod.getCelestialRegistry(level);
        if (registry == null) {
            return; // Prevents NullPointerException in dimensions without celestial registries
        }

        long ticks = NeoGenesisMod.getTicks(level);
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 cameraPos = event.getCamera().getPosition();

        VantagePoint vantagePoint = VantagePoint.get(level, new Vector3d(cameraPos.x, cameraPos.y, cameraPos.z), ticks, partialTick);

        Vector3dc cameraForRenderOrder = vantagePoint instanceof VantagePoint.OnCelestial ? vantagePoint.getPosition() : new Vector3d(cameraPos.x, cameraPos.y, cameraPos.z);

        if (vantagePoint != null) {
            final Registry<Celestial> reg = registry;
            List<Celestial> celestials = registry.stream()
                    .sorted(Comparator.comparingDouble(a -> -a.getPosition(ticks, partialTick, reg).distanceSquared(cameraForRenderOrder)))
                    .toList();

            boolean shouldSkipCurrentPlanet = !NeoGenesisClientConfig.shouldRenderCurrentPlanet();
            MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();

            for (Celestial celestial : celestials) {
                if (shouldSkipCurrentPlanet && vantagePoint instanceof VantagePoint.OnCelestial oc && oc.celestial() == celestial) {
                    continue;
                }

                CelestialType type = celestial.type();
                CelestialRenderer renderer = getRenderer(type);
                if (renderer == null) continue;

                renderer.setup(event, vantagePoint);
                renderer.invoke(event, celestial, vantagePoint);
                renderer.teardown(event, vantagePoint);

                bufferSource.endBatch();
            }
        }
    }
}
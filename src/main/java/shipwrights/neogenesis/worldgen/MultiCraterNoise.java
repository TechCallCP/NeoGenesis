package shipwrights.neogenesis.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

import org.jetbrains.annotations.NotNull;

import shipwrights.neogenesis.NeoGenesisMod;

public class MultiCraterNoise implements DensityFunction {

    public static final ResourceLocation RESOURCE_LOCATION =
            ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "multi_crater");

    private final double[] scales;
    private final ThreadLocal<CraterNoiseSampler.NeighborhoodCache[]> neighborhoodCaches;

    public MultiCraterNoise(double[] scales) {
        this.scales = scales;
        this.neighborhoodCaches = ThreadLocal.withInitial(() -> {
            CraterNoiseSampler.NeighborhoodCache[] caches =
                    new CraterNoiseSampler.NeighborhoodCache[this.scales.length];
            for (int i = 0; i < caches.length; i++) {
                caches[i] = new CraterNoiseSampler.NeighborhoodCache();
            }
            return caches;
        });
    }

    public static final MapCodec<MultiCraterNoise> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.DOUBLE.listOf()
                            .fieldOf("scales")
                            .forGetter(crater -> java.util.Arrays.stream(crater.scales).boxed().toList())
            ).apply(instance, list -> new MultiCraterNoise(list.stream().mapToDouble(Double::doubleValue).toArray()))
    );

    public static final KeyDispatchDataCodec<MultiCraterNoise> CODEC = KeyDispatchDataCodec.of(MAP_CODEC);

    @Override
    public double compute(FunctionContext context) {
        return CraterNoiseSampler.sampleMultiple(
                context.blockX(), context.blockZ(), this.scales, this.neighborhoodCaches.get()
        );
    }

    @Override
    public void fillArray(double[] arr, @NotNull ContextProvider provider) {
        for (int i = 0; i < arr.length; i++) {
            arr[i] = compute(provider.forIndex(i));
        }
    }

    @Override
    public @NotNull DensityFunction mapAll(@NotNull Visitor visitor) {
        return this;
    }

    @Override
    public double minValue() {
        return -1.0;
    }

    @Override
    public double maxValue() {
        return 1.0;
    }

    @Override
    public @NotNull KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
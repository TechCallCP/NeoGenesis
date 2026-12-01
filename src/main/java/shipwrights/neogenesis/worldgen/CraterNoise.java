package shipwrights.neogenesis.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

import org.jetbrains.annotations.NotNull;

import shipwrights.neogenesis.NeoGenesisMod;

public class CraterNoise implements DensityFunction {

    public static final ResourceLocation RESOURCE_LOCATION =
            ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "crater");

    private final double scale;
    private final ThreadLocal<CraterNoiseSampler.NeighborhoodCache> neighborhoodCache =
            ThreadLocal.withInitial(CraterNoiseSampler.NeighborhoodCache::new);

    public CraterNoise(double scale) {
        this.scale = scale;
    }

    public static final MapCodec<CraterNoise> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.DOUBLE.fieldOf("scale").forGetter(crater -> crater.scale)
            ).apply(instance, CraterNoise::new)
    );

    public static final KeyDispatchDataCodec<CraterNoise> CODEC = KeyDispatchDataCodec.of(MAP_CODEC);

    @Override
    public double compute(FunctionContext context) {
        return CraterNoiseSampler.sample(
                context.blockX(), context.blockZ(), this.scale, this.neighborhoodCache.get()
        );
    }

    @Override
    public void fillArray(double[] arr, @NotNull ContextProvider provider) {
        for (int i = 0; i < arr.length; i++) {
            FunctionContext ctx = provider.forIndex(i);
            arr[i] = compute(ctx);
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

package shipwrights.neogenesis.worldgen;

import com.mojang.serialization.MapCodec;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

import org.jetbrains.annotations.NotNull;

public class AsteroidBelt implements DensityFunction {

    public static final AsteroidBelt INSTANCE = new AsteroidBelt();

    public static final MapCodec<AsteroidBelt> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final KeyDispatchDataCodec<AsteroidBelt> CODEC = KeyDispatchDataCodec.of(MAP_CODEC);

    private AsteroidBelt() {}

    @Override
    public double compute(FunctionContext context) {
        double x = context.blockX();
        double y = context.blockY() - 100;
        double z = context.blockZ();

        double majorRadius = 25_000.0;
        double minorRadius = 470.0;

        double q = Math.sqrt(x * x + z * z) - majorRadius;
        double dist = Math.sqrt(q * q + y * y) - minorRadius;

        return Math.min(Math.max(0.0, Math.pow(-dist / 2000.0, 3)), 0.1);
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
        return 0.0;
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


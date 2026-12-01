package shipwrights.neogenesis.space.type;

import com.mojang.serialization.Codec;

import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.NotNull;

import shipwrights.neogenesis.space.properties.CelestialProperties;

import java.util.HashMap;
import java.util.Map;

public interface CelestialType {

    boolean castsLight();

    boolean castsShadow();

    boolean isVisitable();

    @NotNull ResourceLocation getID();

    @NotNull Codec<? extends CelestialProperties> propertiesCodec();

    Map<ResourceLocation, CelestialType> REGISTRY = new HashMap<>();

    static CelestialType get(ResourceLocation id) {
        return REGISTRY.get(id);
    }

    static void register(CelestialType type) {
        REGISTRY.putIfAbsent(type.getID(), type);
    }
}

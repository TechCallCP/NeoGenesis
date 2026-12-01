package shipwrights.neogenesis.space.type;

import com.mojang.serialization.Codec;

import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.NotNull;

import shipwrights.neogenesis.NeoGenesisMod;
import shipwrights.neogenesis.space.properties.CelestialProperties;
import shipwrights.neogenesis.space.properties.EmptyProperties;
import shipwrights.neogenesis.space.properties.PlanetProperties;
import shipwrights.neogenesis.space.properties.StarProperties;

public class BuiltinCelestialTypes {

    public static final CelestialType STAR = new CelestialType() {
        @Override
        public boolean castsLight() { return true; }

        @Override
        public boolean castsShadow() { return false; }

        @Override
        public boolean isVisitable() { return false; }

        @Override
        public @NotNull ResourceLocation getID() {
            return ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "star");
        }

        @Override
        public @NotNull Codec<? extends CelestialProperties> propertiesCodec() {
            return StarProperties.CODEC;
        }
    };

    public static final CelestialType BODY = new CelestialType() {
        @Override
        public boolean castsLight() { return false; }

        @Override
        public boolean castsShadow() { return true; }

        @Override
        public boolean isVisitable() { return true; }

        @Override
        public @NotNull ResourceLocation getID() {
            return ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "body");
        }

        @Override
        public @NotNull Codec<? extends CelestialProperties> propertiesCodec() {
            return PlanetProperties.CODEC;
        }
    };

    public static final CelestialType BLACKHOLE = new CelestialType() {
        @Override
        public boolean castsLight() { return false; }

        @Override
        public boolean castsShadow() { return false; }

        @Override
        public boolean isVisitable() { return false; }

        @Override
        public @NotNull ResourceLocation getID() {
            return ResourceLocation.fromNamespaceAndPath(NeoGenesisMod.MOD_ID, "blackhole");
        }

        @Override
        public @NotNull Codec<? extends CelestialProperties> propertiesCodec() {
            return EmptyProperties.CODEC;
        }
    };

    public static void register() {
        CelestialType.register(STAR);
        CelestialType.register(BODY);
        CelestialType.register(BLACKHOLE);
    }
}

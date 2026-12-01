package shipwrights.neogenesis.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import shipwrights.neogenesis.NeoGenesisMod;
import shipwrights.neogenesis.client.PlanetDimensionEffects;
import shipwrights.neogenesis.space.Celestial;
import shipwrights.neogenesis.space.VantagePoint;
import shipwrights.neogenesis.space.properties.PlanetColorPalette;
import shipwrights.neogenesis.space.properties.PlanetProperties;

@Mixin(value = FogRenderer.class, priority = 1100)
public class FogRendererMixin {

    @WrapOperation(
            method = "setupColor",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;getSkyColor(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;"
            ),
            remap = false
    )
    private static Vec3 genesis$getSkyColor(
            ClientLevel instance, Vec3 pos, float partialTick, Operation<Vec3> original,
            @Share("apparentAngle") LocalDoubleRef apparentAngle
    ) {
        long gameTime = NeoGenesisMod.getTicks(instance);
        VantagePoint vp = VantagePoint.get(instance, new Vector3d(pos.x, pos.y, pos.z), gameTime, partialTick);
        if (vp instanceof VantagePoint.OnCelestial oc) {
            Celestial star = oc.celestial().getNearestStar(gameTime, partialTick, oc.registry());
            Vector3d toStar = new Vector3d(star.getPosition(gameTime, partialTick, oc.registry()))
                    .sub(oc.celestial().getPosition(gameTime, partialTick, oc.registry()))
                    .normalize();

            Quaterniondc rot = new Quaterniond(oc.getRotation()).conjugate();
            toStar.rotate(rot);

            double starUpDot = new Vector3d(0, 1, 0).dot(toStar);
            double starEastDot = new Vector3d(1, 0, 0).dot(toStar);

            double _apparentAngle = java.lang.Math.atan2(starUpDot, starEastDot) / (java.lang.Math.PI * 2.0);
            if (_apparentAngle < 0) {
                _apparentAngle += 1.0;
            }

            apparentAngle.set(_apparentAngle);
            long fakeTime = (long) (_apparentAngle * 24000);

            PlanetColorPalette palette = oc.celestial().properties() instanceof PlanetProperties pp
                    ? pp.atmosphere().color() : new PlanetColorPalette.Overworld();
            return PlanetDimensionEffects.getSkyColor(pos, partialTick, fakeTime, instance, palette);
        }

        apparentAngle.set(instance.getSunAngle(partialTick) / Mth.TWO_PI);
        return original.call(instance, pos, partialTick);
    }

    @Redirect(
            method = "setupColor",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;getSunAngle(F)F"
            ),
            remap = false
    )
    private static float genesis$getSunAngle(ClientLevel instance, float v, @Share("apparentAngle") LocalDoubleRef apparentAngle) {
        return (float) (apparentAngle.get() * java.lang.Math.PI * 2);
    }

    @Redirect(
            method = "setupColor",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;getTimeOfDay(F)F"
            ),
            remap = false
    )
    private static float genesis$getTimeOfDay(ClientLevel instance, float v, @Share("apparentAngle") LocalDoubleRef apparentAngle) {
        return instance.dimensionType().timeOfDay((long) (apparentAngle.get() * 24000));
    }

    @WrapOperation(
            method = "setupColor",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/joml/Vector3f;dot(Lorg/joml/Vector3fc;)F"
            ),
            remap = false
    )
    private static float wrapViewDirectionDot(
            Vector3f instance, Vector3fc v, Operation<Float> original,
            @Local(argsOnly = true, ordinal = 0) float partialTick,
            @Local(argsOnly = true) ClientLevel level
    ) {
        long gameTime = NeoGenesisMod.getTicks(level);
        VantagePoint vp2 = VantagePoint.get(level, new Vector3d(), gameTime, partialTick);
        if (vp2 instanceof VantagePoint.OnCelestial oc) {
            Celestial star = oc.celestial().getNearestStar(gameTime, partialTick, oc.registry());
            Vector3d toStar = new Vector3d(star.getPosition(gameTime, partialTick, oc.registry()))
                    .sub(oc.celestial().getPosition(gameTime, partialTick, oc.registry()))
                    .normalize();

            Quaterniondc rot = new Quaterniond(oc.getRotation()).conjugate();
            toStar.rotate(rot);

            ((Vector3f) v).set(toStar);
        }
        return original.call(instance, v);
    }
}
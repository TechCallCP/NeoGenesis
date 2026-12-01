package shipwrights.neogenesis.content.blockentity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import shipwrights.neogenesis.NeoGenesisMod;
import shipwrights.neogenesis.content.block.GenesisBlocks;

public class GenesisBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, NeoGenesisMod.MOD_ID);

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NavProjectorBlockEntity>> NAV_PROJECTOR =
            BLOCK_ENTITIES.register("nav_projector",
                    () -> BlockEntityType.Builder.of(NavProjectorBlockEntity::new,
                            GenesisBlocks.NAV_PROJECTOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidEngineInterfaceBlockEntity>> VOID_ENGINE_INTERFACE =
            BLOCK_ENTITIES.register("void_engine_interface",
                    () -> BlockEntityType.Builder.of(VoidEngineInterfaceBlockEntity::new,
                            GenesisBlocks.VOID_ENGINE_INTERFACE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidCoreBlockEntity>> VOID_CORE =
            BLOCK_ENTITIES.register("void_core",
                    () -> BlockEntityType.Builder.of(VoidCoreBlockEntity::new,
                            GenesisBlocks.VOID_CORE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TulciteCatalyzerBlockEntity>> TULCITE_CATALYZER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("tulcite_catalyzer_block",
                    () -> BlockEntityType.Builder.of(TulciteCatalyzerBlockEntity::new,
                            GenesisBlocks.TULCITE_CATALYZER_BLOCK.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadarDisplayBlockEntity>> RADAR_DISPLAY =
            BLOCK_ENTITIES.register("radar_display",
                    () -> BlockEntityType.Builder.of(RadarDisplayBlockEntity::new,
                            GenesisBlocks.RADAR_DISPLAY.get()).build(null));
}
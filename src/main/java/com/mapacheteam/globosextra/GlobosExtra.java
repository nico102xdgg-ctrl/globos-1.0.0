package com.mapacheteam.globosextra;

import com.mapacheteam.globosextra.entity.GloboEntity;
import com.mapacheteam.globosextra.block.PilarBlock;
import com.mapacheteam.globosextra.block.SillaBlock;
import com.mapacheteam.globosextra.entity.SeatEntity;
import com.mapacheteam.globosextra.item.LinkToolItem;
import com.mapacheteam.globosextra.item.PlaceEggItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(GlobosExtra.CONTAINER)
public class GlobosExtra {
    public static final String MODID = "globos";
    /** Id interno del contenedor del mod (mods.toml); el contenido se registra bajo "globos". */
    public static final String CONTAINER = "globos_extra";

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);

    public static final RegistryObject<Block> SILLA = BLOCKS.register("silla",
            () -> new SillaBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> PILAR = BLOCKS.register("pilar",
            () -> new PilarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(1.5f).sound(SoundType.STONE).noOcclusion()));
    public static final RegistryObject<Item> SILLA_ITEM = ITEMS.register("silla", () -> new BlockItem(SILLA.get(), new Item.Properties()));
    public static final RegistryObject<Item> PILAR_ITEM = ITEMS.register("pilar", () -> new BlockItem(PILAR.get(), new Item.Properties()));

    /** Asiento invisible que usa la silla. */
    public static final RegistryObject<EntityType<SeatEntity>> SEAT = ENTITIES.register("asiento",
            () -> EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
                    .sized(0.01f, 0.01f).noSave().noSummon().fireImmune().clientTrackingRange(10).updateInterval(20).build("asiento"));
    public static final RegistryObject<EntityType<GloboEntity>> GLOBO = ENTITIES.register("globo",
            () -> EntityType.Builder.<GloboEntity>of(GloboEntity::new, MobCategory.MISC)
                    .sized(0.7f, 1.0f).clientTrackingRange(10).updateInterval(2).fireImmune().build("globo"));

    public static final RegistryObject<Item> GLOBO_HUEVO = ITEMS.register("globo_huevo",
            () -> new PlaceEggItem(GLOBO, 0xD02B2B, 0xF2A0A0, 45f, new Item.Properties()));
    public static final RegistryObject<Item> LINK_TOOL = ITEMS.register("link_tool",
            () -> new LinkToolItem(new Item.Properties().stacksTo(1)));

    public GlobosExtra() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::tabs);
    }

    private void tabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            e.accept(GLOBO_HUEVO);
        } else if (e.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            e.accept(SILLA_ITEM);
            e.accept(PILAR_ITEM);
        } else if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            e.accept(LINK_TOOL);
        }
    }
}

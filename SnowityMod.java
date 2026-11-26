package com.spykirito.snowity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Snowity Mod - Made by SpyKirito_99 */
@Mod(SnowityMod.MODID)
public class SnowityMod {
    public static final String MODID = "snowity";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final RegistryObject<Block> SNOWITY_BOX = BLOCKS.register("snowity_box", SnowityBoxBlock::new);
    public static final RegistryObject<Item> SNOWITY_BOX_ITEM = ITEMS.register("snowity_box",
            () -> new BlockItem(SNOWITY_BOX.get(), new Item.Properties()));

    public static final RegistryObject<EntityType<SnowityEntity>> SNOWITY = ENTITIES.register("snowity",
            () -> EntityType.Builder.<SnowityEntity>of(SnowityEntity::new, MobCategory.CREATURE)
                    .sized(0.5F, 0.5F).clientTrackingRange(8).build("snowity"));

    public static final RegistryObject<Item> SNOWITY_SPAWN_EGG = ITEMS.register("snowity_spawn_egg",
            () -> new ForgeSpawnEggItem(SNOWITY, 0xFFFFFF, 0x55AAFF, new Item.Properties()));

    public SnowityMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        bus.addListener(this::onAttributes);
        bus.addListener(this::onTabs);
        MinecraftForge.EVENT_BUS.register(StartupHandler.class);
    }

    private void onAttributes(EntityAttributeCreationEvent e) {
        e.put(SNOWITY.get(), SnowityEntity.createAttributes().build());
    }

    private void onTabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) e.accept(SNOWITY_BOX_ITEM);
        if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) e.accept(SNOWITY_SPAWN_EGG);
    }
}

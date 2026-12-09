package com.example.flyingbomb;

import com.example.flyingbomb.entity.FlyingBombEntity;
import com.example.flyingbomb.network.SpacePressPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(FlyingBombMod.MODID)
public class FlyingBombMod {
    public static final String MODID = "flyingbomb";

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<EntityType<FlyingBombEntity>> FLYING_BOMB = ENTITIES.register(
            "flying_bomb",
            () -> EntityType.Builder.<FlyingBombEntity>of(FlyingBombEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 0.8F)
                    .clientTrackingRange(10)
                    .build("flying_bomb"));

    public static final RegistryObject<Item> FLYING_BOMB_SPAWN_EGG = ITEMS.register(
            "flying_bomb_spawn_egg",
            () -> new ForgeSpawnEggItem(FLYING_BOMB, 0x1A1A1A, 0xFF3300, new Item.Properties()));

    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MODID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public FlyingBombMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::registerAttributes);
        bus.addListener(this::addToTabs);

        CHANNEL.registerMessage(0, SpacePressPacket.class, SpacePressPacket::encode,
                SpacePressPacket::decode, SpacePressPacket::handle);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(FLYING_BOMB.get(), FlyingBombEntity.createAttributes().build());
    }

    private void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(FLYING_BOMB_SPAWN_EGG);
        }
    }
}

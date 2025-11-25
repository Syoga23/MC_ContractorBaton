package com.syoga78.contractor_baton;

import com.syoga78.contractor_baton.component.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;



@Mod(MainModClass.MOD_ID)
public class MainModClass {

    public static int STUN_TICKS = 100;  //60 - 3 seconds
    private static final String STUN_KEY = "StunTicks";
    private static final String ACCUM_HITS_KEY = "AccumulatedHits";


    public static final String MOD_ID = "contractor_baton";

    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MainModClass.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);



    public static final DeferredBlock<Block> EXAMPLE_BLOCK = BLOCKS.registerSimpleBlock("example_block", BlockBehaviour.Properties.of().mapColor(MapColor.STONE));

    public static final DeferredItem<BlockItem> EXAMPLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("example_block", EXAMPLE_BLOCK);

    public static final DeferredItem<Item> EXAMPLE_ITEM = ITEMS.registerSimpleItem("example_item", new Item.Properties().food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));

    public static final DeferredItem<Item> CONTRACTOR_BATON_ITEM = ITEMS.register("contractor_baton",
            () -> new ContractorBatonItem(new Item.Properties().attributes(SwordItem.createAttributes(Tiers.WOOD,0, -2.9f)).stacksTo(1)));




    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.examplemod"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> EXAMPLE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {

                output.accept(EXAMPLE_ITEM.get());
                output.accept(CONTRACTOR_BATON_ITEM.get());

            }).build());

    public MainModClass(IEventBus modEventBus, ModContainer modContainer) {

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::onClientSetup);
        ModDataComponents.register(modEventBus);

        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);

        ModSounds.SOUND_EVENTS.register(modEventBus);

        CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::addCreative);

        NeoForge.EVENT_BUS.register(this);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    private void onClientSetup(FMLClientSetupEvent event){
        ItemProperties.register(MainModClass.CONTRACTOR_BATON_ITEM.get(), ResourceLocation.fromNamespaceAndPath(MainModClass.MOD_ID, "enabled"),
                (itemStack, level, entity, seed) -> itemStack.getOrDefault(ModDataComponents.ENABLED, false) ? 1f : 0f);

        MainModClass.LOGGER.info("HELLO FROM CLIENT SETUP");
        MainModClass.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());

    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(EXAMPLE_BLOCK_ITEM);
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingIncomingDamageEvent event) {

        DamageSource source = event.getSource();
        if (source.getEntity() == null) return;

        if (!(source.getEntity() instanceof Player attacker)) return;

        LivingEntity target = event.getEntity();
        if (target instanceof Player || target.getType().is(Tags.EntityTypes.BOSSES)) return;

        ItemStack weapon = attacker.getWeaponItem();
        if (weapon.getItem() instanceof ContractorBatonItem) {
            int currentHits = target.getPersistentData().getInt(ACCUM_HITS_KEY);
            currentHits++;
            target.getPersistentData().putInt(ACCUM_HITS_KEY, currentHits);

            if (currentHits >= 2) {
                target.getPersistentData().putInt(STUN_KEY, STUN_TICKS);
                target.getPersistentData().putInt(ACCUM_HITS_KEY, 0);
            }
        }
    }

    private static void freezeEntity(LivingEntity mob) {
        mob.setYRot(mob.yRotO);
        mob.setXRot(mob.xRotO);
        if (mob instanceof Mob m) {
            m.getNavigation().stop();
            m.getMoveControl().setWantedPosition(m.getX(), m.getY(), m.getZ(), 0.0);
        }
    }

    @SubscribeEvent
    public void onServerTick(EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof LivingEntity e) {
            int t = e.getPersistentData().getInt(STUN_KEY);
            if (t > 0) {
                e.getPersistentData().putInt(STUN_KEY, t - 1);
                freezeEntity(e);
            }
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }
}

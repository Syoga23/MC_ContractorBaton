package com.syoga78.contractor_baton;

import com.mojang.logging.LogUtils;
import com.syoga78.contractor_baton.component.ModDataComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;


public class ContractorBatonItem extends Item {

    public static final Logger LOGGER = LogUtils.getLogger();

    public ContractorBatonItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level world, @NotNull Player player, @NotNull InteractionHand hand) {
        if (!world.isClientSide) {
            ItemStack stack = player.getItemInHand(hand);

            boolean isCurrentlyEnabled = stack.getOrDefault(ModDataComponents.ENABLED, false);
            boolean newEnabled = !isCurrentlyEnabled;
            stack.set(ModDataComponents.ENABLED, newEnabled);

            world.playSound(null, player.getOnPos(), ModSounds.CONTRACTOR_BATON_TOGGLE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);

            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, LivingEntity attacker){
        Level level = attacker.level();
        if (!level.isClientSide) {





            boolean isCurrentlyEnabled = stack.getOrDefault(ModDataComponents.ENABLED, false);

            if(isCurrentlyEnabled){
                level.playSound(null, target.getOnPos(), ModSounds.CONTRACTOR_BATON_HIT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                target.hurt(attacker.damageSources().lightningBolt(), 2);
            }

        }
        return super.hurtEnemy(stack, target, attacker);
    }



}


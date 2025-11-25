package com.syoga78.contractor_baton;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.EntityType;
import org.slf4j.Logger;


import java.util.Set;

public class MyEventHandler {

    public static final Logger LOGGER = LogUtils.getLogger();

    private static final Set<EntityType<?>> EXCLUDES = Set.of(
            EntityType.PLAYER,
            EntityType.SKELETON,
            EntityType.ZOMBIE,
            EntityType.WITHER
    );

    private static final String HIT_COUNT_KEY = "ToggleSwordHitCount";
    private static final String STUN_TICKS_KEY = "ToggleSwordStunTicks";
    private static final int STUN_DURATION_TICKS = 60;  // 3 секунды (в тиках)
    private static final int HITS_TO_STUN = 2;





}

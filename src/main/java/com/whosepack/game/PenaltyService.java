package com.whosepack.game;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class PenaltyService {
    private static final int FIVE_SECONDS_TICKS = 5 * 20;
    private static final Set<EntityType<?>> BLACKLISTED_MOBS = Set.of(
            EntityType.ENDER_DRAGON,
            EntityType.WITHER,
            EntityType.BLAZE,
            EntityType.ENDERMAN
    );
    private static final List<EntityType<? extends MobEntity>> ALLOWED_MOBS = new ArrayList<>();

    static {
        for (EntityType<?> type : Registries.ENTITY_TYPE) {
            if (isAllowedMob(type)) {
                @SuppressWarnings("unchecked")
                EntityType<? extends MobEntity> mobType = (EntityType<? extends MobEntity>) type;
                ALLOWED_MOBS.add(mobType);
            }
        }
    }

    private PenaltyService() {
    }

    public record PenaltyResult(boolean debuff, String detail) {
    }

    public static PenaltyResult applyRandomPenalty(ServerPlayerEntity target) {
        Random random = target.getRandom();
        if (random.nextBoolean()) {
            return applyRandomDebuff(target, random);
        } else {
            return spawnRandomMobNear(target, random);
        }
    }

    private static boolean isAllowedMob(EntityType<?> type) {
        if (BLACKLISTED_MOBS.contains(type)) {
            return false;
        }
        return type.isSummonable()
                && type.getSpawnGroup() != SpawnGroup.MISC;
    }

    private static PenaltyResult applyRandomDebuff(ServerPlayerEntity target, Random random) {
        int pick = random.nextInt(5);
        StatusEffectInstance effect;
        String name;
        switch (pick) {
            case 0 -> {
                effect = new StatusEffectInstance(StatusEffects.POISON, FIVE_SECONDS_TICKS, 0);
                name = "中毒";
            }
            case 1 -> {
                effect = new StatusEffectInstance(StatusEffects.WITHER, FIVE_SECONDS_TICKS, 0);
                name = "凋零";
            }
            case 2 -> {
                effect = new StatusEffectInstance(StatusEffects.BLINDNESS, FIVE_SECONDS_TICKS, 0);
                name = "失明";
            }
            case 3 -> {
                effect = new StatusEffectInstance(StatusEffects.SLOWNESS, FIVE_SECONDS_TICKS, 2);
                name = "缓慢 III";
            }
            default -> {
                effect = new StatusEffectInstance(StatusEffects.WEAKNESS, FIVE_SECONDS_TICKS, 0);
                name = "虚弱";
            }
        }
        target.addStatusEffect(effect);
        return new PenaltyResult(true, name);
    }

    private static PenaltyResult spawnRandomMobNear(ServerPlayerEntity target, Random random) {
        if (ALLOWED_MOBS.isEmpty()) {
            return new PenaltyResult(false, "生成失败");
        }

        EntityType<? extends MobEntity> chosen = ALLOWED_MOBS.get(random.nextInt(ALLOWED_MOBS.size()));
        ServerWorld world = target.getServerWorld();

        double dx = random.nextBetween(-3, 3);
        double dz = random.nextBetween(-3, 3);
        BlockPos spawnPos = BlockPos.ofFloored(target.getX() + dx, target.getY(), target.getZ() + dz);
        BlockPos safePos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, spawnPos);

        Entity entity = chosen.spawn(world, safePos, SpawnReason.EVENT);
        if (!(entity instanceof MobEntity mob)) {
            if (entity != null) {
                entity.discard();
            }
            return new PenaltyResult(false, "生成失败");
        }

        mob.refreshPositionAndAngles(
                safePos.getX() + 0.5,
                safePos.getY(),
                safePos.getZ() + 0.5,
                MathHelper.wrapDegrees(random.nextFloat() * 360.0F),
                0.0F
        );
        return new PenaltyResult(false, chosen.getName().getString());
    }
}

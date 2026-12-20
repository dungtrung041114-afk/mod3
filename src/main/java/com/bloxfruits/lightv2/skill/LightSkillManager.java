package com.bloxfruits.lightv2.skill;

import com.bloxfruits.lightv2.data.LightPlayerData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class LightSkillManager {

    public static void handleSkillInput(ServerPlayerEntity player, String key) {
        LightPlayerData.State state = LightPlayerData.get(player);
        if (!state.hasLightFruit) return;

        ServerWorld world = player.getEntityWorld();

        switch (key) {
            case "M1" -> {
                if (state.cdM1 <= 0) {
                    castM1(player, world);
                    state.cdM1 = 10;
                }
            }
            case "Z" -> {
                if (state.cdZ <= 0) {
                    castZ(player, world);
                    state.cdZ = 80;
                }
            }
            case "X" -> {
                if (state.cdX <= 0) {
                    state.beamTicksRemaining = 30;
                    state.cdX = 140;
                    world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GUARDIAN_ATTACK, SoundCategory.PLAYERS, 1.5F, 1.3F);
                }
            }
            case "C" -> {
                if (state.cdC <= 0) {
                    castC(player, world);
                    state.cdC = 180;
                }
            }
            case "V" -> {
                if (state.cdV <= 0) {
                    castV(player, world);
                    state.cdV = 260;
                }
            }
            case "F" -> {
                if (state.isFlying) {
                    state.isFlying = false;
                    state.cdF = 40;
                } else if (state.cdF <= 0) {
                    state.isFlying = true;
                    world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.PLAYERS, 1.0F, 1.8F);
                }
            }
        }
        LightPlayerData.syncToClient(player);
    }

    public static void tickPlayer(ServerPlayerEntity player) {
        LightPlayerData.State state = LightPlayerData.get(player);
        if (!state.hasLightFruit) return;

        ServerWorld world = player.getEntityWorld();
        boolean dirty = false;

        if (state.cdM1 > 0) { state.cdM1--; dirty = true; }
        if (state.cdZ > 0) { state.cdZ--; dirty = true; }
        if (state.cdX > 0) { state.cdX--; dirty = true; }
        if (state.cdC > 0) { state.cdC--; dirty = true; }
        if (state.cdV > 0) { state.cdV--; dirty = true; }
        if (state.cdF > 0) { state.cdF--; dirty = true; }

        if (state.beamTicksRemaining > 0) {
            tickXBeam(player, world, state.beamTicksRemaining == 1);
            state.beamTicksRemaining--;
        }

        if (state.isFlying) {
            tickF(player, world);
        }

        if (dirty && player.age % 5 == 0) {
            LightPlayerData.syncToClient(player);
        }
    }

    public static void castM1(ServerPlayerEntity player, ServerWorld world) {
        Vec3d start = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0F);
        for (int i = 1; i <= 4; i++) {
            Vec3d pos = start.add(look.multiply(i * 1.1));
            world.spawnParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 4, 0.1, 0.1, 0.1, 0.01);
            world.spawnParticles(ParticleTypes.WAX_ON, pos.x, pos.y, pos.z, 2, 0.15, 0.15, 0.15, 0.01);
        }
        Box hitBox = player.getBoundingBox().stretch(look.multiply(4.5)).expand(1.2);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, hitBox, e -> e != player)) {
            target.damage(world, player.getDamageSources().playerAttack(player), 7.5F);
        }
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 1.6F);
    }

    public static void castZ(ServerPlayerEntity player, ServerWorld world) {
        Vec3d start = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0F);
        Vec3d hitPos = start.add(look.multiply(36.0));

        for (double d = 0.5; d <= 36.0; d += 0.5) {
            Vec3d point = start.add(look.multiply(d));
            world.spawnParticles(ParticleTypes.END_ROD, point.x, point.y, point.z, 4, 0.06, 0.06, 0.06, 0.0);
            world.spawnParticles(ParticleTypes.WAX_ON, point.x, point.y, point.z, 2, 0.1, 0.1, 0.1, 0.0);

            Box box = new Box(point.subtract(1.0, 1.0, 1.0), point.add(1.0, 1.0, 1.0));
            List<LivingEntity> hits = world.getEntitiesByClass(LivingEntity.class, box, e -> e != player);
            if (!hits.isEmpty() || !world.getBlockState(BlockPos.ofFloored(point)).isAir()) {
                hitPos = point;
                break;
            }
        }

        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, hitPos.x, hitPos.y, hitPos.z, 1, 0, 0, 0, 0);
        world.spawnParticles(ParticleTypes.END_ROD, hitPos.x, hitPos.y, hitPos.z, 45, 1.5, 1.5, 1.5, 0.2);
        world.playSound(null, BlockPos.ofFloored(hitPos), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.1F, 1.3F);

        Box explosionBox = new Box(hitPos.subtract(4.2, 4.2, 4.2), hitPos.add(4.2, 4.2, 4.2));
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, explosionBox, e -> e != player)) {
            target.damage(world, player.getDamageSources().magic(), 17.0F);
            target.addVelocity(look.x * 1.3, 0.55, look.z * 1.3);
            target.velocityDirty = true;
        }
    }

    public static void tickXBeam(ServerPlayerEntity player, ServerWorld world, boolean isFinalTick) {
        Vec3d start = player.getEyePos().subtract(0, 0.2, 0);
        Vec3d look = player.getRotationVec(1.0F);
        double maxRange = 28.0;
        Vec3d endPos = start.add(look.multiply(maxRange));

        for (double d = 1.0; d <= maxRange; d += 0.5) {
            Vec3d checkPos = start.add(look.multiply(d));
            if (!world.getBlockState(BlockPos.ofFloored(checkPos)).isAir()) {
                endPos = checkPos;
                break;
            }
        }

        double actualDist = start.distanceTo(endPos);
        for (double d = 0.8; d <= actualDist; d += 0.45) {
            Vec3d p = start.add(look.multiply(d));
            world.spawnParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 6, 0.35, 0.35, 0.35, 0.01);
            world.spawnParticles(ParticleTypes.WAX_ON, p.x, p.y, p.z, 4, 0.55, 0.55, 0.55, 0.02);
        }

        world.spawnParticles(ParticleTypes.END_ROD, start.x + look.x, start.y + look.y, start.z + look.z, 1, 0, 0, 0, 0);

        if (isFinalTick) {
            world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, endPos.x, endPos.y, endPos.z, 1, 0, 0, 0, 0);
            world.spawnParticles(ParticleTypes.END_ROD, endPos.x, endPos.y, endPos.z, 35, 1.3, 1.3, 1.3, 0.15);
            world.playSound(null, BlockPos.ofFloored(endPos), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.1F, 1.5F);
        }

        Box beamBox = new Box(start, endPos).expand(2.0);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, beamBox, e -> e != player)) {
            Vec3d targetCenter = target.getEntityPos().add(0, 1.0, 0);
            Vec3d toTarget = targetCenter.subtract(start);
            double proj = toTarget.dotProduct(look);
            if (proj >= 0 && proj <= actualDist) {
                Vec3d closestPoint = start.add(look.multiply(proj));
                if (targetCenter.distanceTo(closestPoint) <= 2.3) {
                    if (player.age % 5 == 0) {
                        target.damage(world, player.getDamageSources().magic(), 3.5F);
                    }
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 15, 6));
                    if (isFinalTick) {
                        target.setVelocity(look.x * 1.6, 0.45, look.z * 1.6);
                    } else {
                        Vec3d pull = closestPoint.subtract(targetCenter).multiply(0.35);
                        target.setVelocity(pull.x, 0.05, pull.z);
                    }
                    target.velocityDirty = true;
                }
            }
        }
    }

    public static void castC(ServerPlayerEntity player, ServerWorld world) {
        Vec3d look = player.getRotationVec(1.0F);
        double dashDist = 15.0;

        for (double d = 0; d <= dashDist; d += 0.5) {
            Vec3d p = player.getEntityPos().add(0, 1.0, 0).add(look.multiply(d));
            world.spawnParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 6, 0.3, 0.3, 0.3, 0.05);
            world.spawnParticles(ParticleTypes.WAX_ON, p.x, p.y, p.z, 3, 0.4, 0.4, 0.4, 0.05);
        }

        Box dashBox = player.getBoundingBox().stretch(look.multiply(dashDist)).expand(2.2);
        List<LivingEntity> targets = world.getEntitiesByClass(LivingEntity.class, dashBox, e -> e != player);

        if (!targets.isEmpty()) {
            LivingEntity victim = targets.get(0);
            Vec3d slamPos = victim.getEntityPos();

            for (int i = 0; i < 10; i++) {
                double ox = (world.random.nextDouble() - 0.5) * 4.5;
                double oy = world.random.nextDouble() * 3.5;
                double oz = (world.random.nextDouble() - 0.5) * 4.5;
                world.spawnParticles(ParticleTypes.END_ROD, slamPos.x + ox, slamPos.y + oy, slamPos.z + oz, 12, 0.2, 0.2, 0.2, 0.12);
                world.spawnParticles(ParticleTypes.END_ROD, slamPos.x + ox, slamPos.y + oy, slamPos.z + oz, 1, 0, 0, 0, 0);
            }

            victim.addVelocity(0, -2.0, 0);
            victim.velocityDirty = true;
            victim.damage(world, player.getDamageSources().magic(), 23.0F);

            player.requestTeleport(slamPos.x, slamPos.y + 1.5, slamPos.z);
            world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, slamPos.x, slamPos.y, slamPos.z, 1, 0, 0, 0, 0);
            world.playSound(null, BlockPos.ofFloored(slamPos), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 1.2F, 1.4F);
        } else {
            player.setVelocity(look.x * 2.4, 0.35, look.z * 2.4);
            player.velocityDirty = true;
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.6F);
        }
    }

    public static void castV(ServerPlayerEntity player, ServerWorld world) {
        Vec3d start = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0F);
        Vec3d center = start.add(look.multiply(22.0));

        for (double d = 1.0; d <= 24.0; d += 0.5) {
            Vec3d check = start.add(look.multiply(d));
            if (!world.getBlockState(BlockPos.ofFloored(check)).isAir()) {
                center = check;
                break;
            }
        }

        for (int deg = 0; deg < 360; deg += 8) {
            double rad = Math.toRadians(deg);
            world.spawnParticles(ParticleTypes.END_ROD, center.x + Math.cos(rad) * 6.5, center.y + 0.3, center.z + Math.sin(rad) * 6.5, 2, 0, 0, 0, 0);
        }

        for (int i = 0; i < 12; i++) {
            double bx = center.x + (world.random.nextDouble() - 0.5) * 11.0;
            double bz = center.z + (world.random.nextDouble() - 0.5) * 11.0;
            for (double y = center.y + 20.0; y >= center.y - 1.0; y -= 0.75) {
                world.spawnParticles(ParticleTypes.END_ROD, bx, y, bz, 5, 0.25, 0.1, 0.25, 0.01);
                world.spawnParticles(ParticleTypes.WAX_ON, bx, y, bz, 3, 0.35, 0.1, 0.35, 0.01);
            }
            world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, bx, center.y + 0.5, bz, 1, 0, 0, 0, 0);
        }

        Box aoeBox = new Box(center.subtract(7.0, 4.0, 7.0), center.add(7.0, 8.0, 7.0));
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, aoeBox, e -> e != player)) {
            target.damage(world, player.getDamageSources().magic(), 30.0F);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 70, 5));
        }
        world.playSound(null, BlockPos.ofFloored(center), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 1.5F, 1.1F);
    }

    public static void tickF(ServerPlayerEntity player, ServerWorld world) {
        Vec3d look = player.getRotationVec(1.0F);
        player.setVelocity(look.multiply(2.4));
        player.velocityDirty = true;
        player.fallDistance = 0.0F;
        world.spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.25, 0.25, 0.25, 0.02);
        world.spawnParticles(ParticleTypes.WAX_ON, player.getX(), player.getY() + 1.0, player.getZ(), 6, 0.35, 0.35, 0.35, 0.02);
    }
}

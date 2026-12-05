package dev.lunex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class LunexFeatures {

    private static Entity target = null;
    private static int targetTicks = 0;
    private static boolean addedNightVision = false;

    /** Called when the player attacks an entity. */
    public static void onAttack(Entity e) {
        if (target != null && target != e) target.setGlowing(false);
        target = e;
        targetTicks = 100; // 5 seconds
    }

    public static boolean isOurNightVision(StatusEffectInstance e) {
        return addedNightVision && e.getEffectType().equals(StatusEffects.NIGHT_VISION);
    }

    /** Clears the fire flag on the local player (used every tick and every frame). */
    public static void clearFire(MinecraftClient mc) {
        if (!LunexSettings.noFire || mc.player == null) return;
        if (mc.player.isOnFire()) {
            mc.player.setFireTicks(0);
            mc.player.setOnFire(false);
        }
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) {
            target = null;
            addedNightVision = false;
            return;
        }

        // ---- Fullbright (client-side night vision, no icon, no particles)
        if (LunexSettings.fullbright) {
            StatusEffectInstance cur = p.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || (addedNightVision && cur.getDuration() < 2000)) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 20000, 0, false, false, false));
                addedNightVision = true;
            }
        } else if (addedNightVision) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            addedNightVision = false;
        }

        // ---- No fire overlay
        clearFire(mc);

        // ---- Target ESP (glowing outline on the entity you last hit)
        if (target != null) {
            if (!LunexSettings.targetEsp || targetTicks <= 0 || target.isRemoved()) {
                target.setGlowing(false);
                target = null;
            } else {
                target.setGlowing(true);
                targetTicks--;
            }
        }
    }
}

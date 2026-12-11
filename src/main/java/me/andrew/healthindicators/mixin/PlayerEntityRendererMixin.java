package me.andrew.healthindicators.mixin;

import me.andrew.healthindicators.HealthState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.registry.tag.ItemTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    @Inject(
            method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void healthindicators$update(PlayerLikeEntity entity, PlayerEntityRenderState state, float tickDelta, CallbackInfo ci) {
        boolean show = entity != MinecraftClient.getInstance().player
                && (!entity.isInvisible() || healthindicators$wearsArmor(entity));

        ((HealthState) state).healthindicators$set(show, entity.getHealth(), entity.getMaxHealth(), entity.getAbsorptionAmount());
    }

    @Unique
    private static boolean healthindicators$wearsArmor(PlayerLikeEntity entity) {
        return entity.getEquippedStack(EquipmentSlot.HEAD).isIn(ItemTags.HEAD_ARMOR)
                || entity.getEquippedStack(EquipmentSlot.CHEST).isIn(ItemTags.CHEST_ARMOR)
                || entity.getEquippedStack(EquipmentSlot.LEGS).isIn(ItemTags.LEG_ARMOR)
                || entity.getEquippedStack(EquipmentSlot.FEET).isIn(ItemTags.FOOT_ARMOR);
    }
}

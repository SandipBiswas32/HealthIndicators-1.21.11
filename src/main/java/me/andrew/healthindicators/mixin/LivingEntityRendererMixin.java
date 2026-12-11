package me.andrew.healthindicators.mixin;

import me.andrew.healthindicators.Config;
import me.andrew.healthindicators.HealthState;
import me.andrew.healthindicators.HeartType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Atlases;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(
            method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
            at = @At("TAIL")
    )
    private void healthindicators$render(LivingEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        if (!Config.getRenderingEnabled()) return;
        if (!(state instanceof PlayerEntityRenderState playerState)) return;

        HealthState health = (HealthState) playerState;
        if (!health.healthindicators$show()) return;

        matrices.push();

        matrices.translate(0.0, state.height + 0.5, 0.0);
        if (state.displayName != null) {
            matrices.translate(0.0, 9.0 * 1.15 * 0.025, 0.0);
            if (playerState.playerName != null) {
                matrices.translate(0.0, 9.0 * 1.15 * 0.025, 0.0);
            }
        }

        matrices.multiply(camera.orientation);
        matrices.scale(-1.0F, 1.0F, 1.0F);
        matrices.scale(0.025F, 0.025F, 0.025F);
        matrices.translate(0.0F, Config.getHeartOffset(), 0.0F);

        int healthRed = MathHelper.ceil(health.healthindicators$health());
        int maxHealth = MathHelper.ceil(health.healthindicators$maxHealth());
        int healthYellow = MathHelper.ceil(health.healthindicators$absorption());

        int heartsRed = MathHelper.ceil(healthRed / 2.0f);
        boolean lastRedHalf = (healthRed & 1) == 1;
        int heartsNormal = MathHelper.ceil(maxHealth / 2.0f);
        int heartsYellow = MathHelper.ceil(healthYellow / 2.0f);
        boolean lastYellowHalf = (healthYellow & 1) == 1;
        int heartsTotal = heartsNormal + heartsYellow;

        int heartsPerRow = Config.getHeartStackingEnabled() ? 10 : Math.max(heartsTotal, 1);
        int rowsTotal = (heartsTotal + heartsPerRow - 1) / heartsPerRow;
        int rowOffset = Math.max(10 - (rowsTotal - 2), 3);

        float maxX = (Math.min(heartsTotal, heartsPerRow) * 8 + 1) / 2.0f;
        for (int heart = 0; heart < heartsTotal; heart++) {
            float x = maxX - (heart % heartsPerRow) * 8;
            int row = heart / heartsPerRow;
            float y = row * rowOffset;
            float z = row * 0.1F;
            healthindicators$drawHeart(matrices, queue, x, y, z, HeartType.EMPTY);

            HeartType type = null;
            if (heart < heartsRed) {
                type = heart == heartsRed - 1 && lastRedHalf ? HeartType.RED_HALF : HeartType.RED_FULL;
            } else if (heart >= heartsNormal) {
                type = heart == heartsTotal - 1 && lastYellowHalf ? HeartType.YELLOW_HALF : HeartType.YELLOW_FULL;
            }
            if (type != null) {
                // Slightly in front of the empty container to avoid flickering
                healthindicators$drawHeart(matrices, queue, x, y, z + 0.05F, type);
            }
        }

        matrices.pop();
    }

    @Unique
    private static void healthindicators$drawHeart(MatrixStack matrices, OrderedRenderCommandQueue queue, float x, float y, float z, HeartType type) {
        SpriteAtlasTexture atlas = MinecraftClient.getInstance().getAtlasManager().getAtlasTexture(Atlases.GUI);
        Sprite sprite = atlas.getSprite(type.texture);
        float size = 9.0F;

        queue.submitCustom(matrices, RenderLayers.text(sprite.getAtlasId()), (entry, buffer) -> {
            healthindicators$vertex(entry, buffer, x, y - size, z, sprite.getMinU(), sprite.getMaxV());
            healthindicators$vertex(entry, buffer, x - size, y - size, z, sprite.getMaxU(), sprite.getMaxV());
            healthindicators$vertex(entry, buffer, x - size, y, z, sprite.getMaxU(), sprite.getMinV());
            healthindicators$vertex(entry, buffer, x, y, z, sprite.getMinU(), sprite.getMinV());
        });
    }

    @Unique
    private static void healthindicators$vertex(MatrixStack.Entry entry, VertexConsumer buffer, float x, float y, float z, float u, float v) {
        buffer.vertex(entry, x, y, z).color(-1).texture(u, v).light(LightmapTextureManager.MAX_LIGHT_COORDINATE);
    }
}

package dev.adf.eyclans.mixin.client;

import dev.adf.eyclans.client.render.ClanTagRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class PlayerEntityRendererMixin<T extends Entity> {

    @Inject(method = "renderLabelIfPresent", at = @At("TAIL"))
    private void eyclans$renderClanTag(T entity, Text text, MatrixStack matrices,
                                       VertexConsumerProvider vertexConsumers, int light,
                                       CallbackInfo ci) {
        if (entity instanceof PlayerEntity player) {
            ClanTagRenderer.renderClanTag(player, matrices, vertexConsumers, light);
        }
    }
}

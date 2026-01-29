package dev.adf.eyclans.mixin.client;

import dev.adf.eyclans.client.render.ClanTagRenderer;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class PlayerEntityRendererMixin<T extends Entity, S extends EntityRenderState> {

    @Inject(method = "renderLabelIfPresent", at = @At("TAIL"))
    private void eyclans$renderClanTag(S state, MatrixStack matrices,
                                       OrderedRenderCommandQueue queue,
                                       CameraRenderState cameraState,
                                       CallbackInfo ci) {
        ClanTagRenderer.renderClanTag(state, matrices, queue, cameraState);
    }
}

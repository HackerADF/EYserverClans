package dev.adf.eyclans.client.render;

import dev.adf.eyclans.client.config.ClansConfig;
import dev.adf.eyclans.client.core.TeamManager;
import dev.adf.eyclans.client.data.PlayerRelation;
import dev.adf.eyclans.client.data.RelationType;
import dev.adf.eyclans.client.data.Team;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ClanTagRenderer {

    public static void renderClanTag(EntityRenderState state, MatrixStack matrices,
                                     OrderedRenderCommandQueue queue,
                                     CameraRenderState cameraState) {
        if (!(state instanceof PlayerEntityRenderState playerState)) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        // Resolve the actual player entity from the render state ID
        Entity entity = client.world.getEntityById(playerState.id);
        if (!(entity instanceof PlayerEntity player)) return;
        if (player == client.player) return;

        TeamManager mgr = TeamManager.getInstance();
        ClansConfig config = mgr.getConfig();
        if (!mgr.shouldDisplayTags()) return;

        String targetUuid = player.getUuidAsString();
        String myUuid = client.player.getUuidAsString();

        Team targetTeam = mgr.getTeamByMember(targetUuid);
        PlayerRelation relation = mgr.getRelationForPlayer(myUuid, targetUuid);

        if (targetTeam == null && relation == null) return;
        if (state.squaredDistanceToCamera > 4096.0) return;

        // Render clan tag above nametag
        if (targetTeam != null && config.isShowClanTags()) {
            String formatted = String.format(config.getTagFormat(), targetTeam.getTag());
            int teamColor = targetTeam.parseColor();

            Text tagText = Text.literal(formatted)
                    .setStyle(Style.EMPTY.withColor(teamColor).withBold(config.isTagBold()));

            queue.submitLabel(matrices, state.nameLabelPos, -10, tagText,
                    !state.sneaking, state.light, state.squaredDistanceToCamera, cameraState);
        }

        // Render KOS / relation indicator
        if (relation != null) {
            int yOffset = targetTeam != null ? -20 : -10;

            if (relation.getType() == RelationType.KOS && config.isShowKosIndicator()) {
                Text kosText = Text.literal("K.O.S.")
                        .formatted(Formatting.DARK_RED, Formatting.BOLD);
                queue.submitLabel(matrices, state.nameLabelPos, yOffset, kosText,
                        !state.sneaking, state.light, state.squaredDistanceToCamera, cameraState);

            } else if (config.isShowRelationIndicator()) {
                Formatting color = relation.getType() == RelationType.ALLY
                        ? Formatting.GREEN : Formatting.RED;
                Text relText = Text.literal(relation.getType().getDisplayName()).formatted(color);
                queue.submitLabel(matrices, state.nameLabelPos, yOffset, relText,
                        !state.sneaking, state.light, state.squaredDistanceToCamera, cameraState);
            }
        }
    }
}

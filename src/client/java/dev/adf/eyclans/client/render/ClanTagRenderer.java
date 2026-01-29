package dev.adf.eyclans.client.render;

import dev.adf.eyclans.client.config.ClansConfig;
import dev.adf.eyclans.client.core.TeamManager;
import dev.adf.eyclans.client.data.PlayerRelation;
import dev.adf.eyclans.client.data.RelationType;
import dev.adf.eyclans.client.data.Team;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.joml.Matrix4f;

public class ClanTagRenderer {

    public static void renderClanTag(PlayerEntity player, MatrixStack matrices,
                                     VertexConsumerProvider vertexConsumers, int light) {
        TeamManager mgr = TeamManager.getInstance();
        ClansConfig config = mgr.getConfig();

        if (!mgr.shouldDisplayTags()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        // Don't render our own tag (we can't see above our own head normally)
        if (player == client.player) return;

        String targetUuid = player.getUuidAsString();
        String myUuid = client.player.getUuidAsString();

        // Check for KOS / relation first
        PlayerRelation relation = mgr.getRelationForPlayer(myUuid, targetUuid);

        // Find the target player's team
        Team targetTeam = mgr.getTeamByMember(targetUuid);

        boolean hasTag = targetTeam != null;
        boolean hasRelation = relation != null;

        if (!hasTag && !hasRelation) return;

        EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
        double distance = dispatcher.getSquaredDistanceToCamera(player);
        if (distance > 4096.0) return; // 64 blocks max

        TextRenderer textRenderer = client.textRenderer;

        // ── Render clan tag ─────────────────────────────────────────────
        if (hasTag && config.isShowClanTags()) {
            String formattedTag = String.format(config.getTagFormat(), targetTeam.getTag());
            int teamColor = targetTeam.parseColor();

            Text tagText = Text.literal(formattedTag)
                    .setStyle(Style.EMPTY.withColor(teamColor).withBold(config.isTagBold()));

            float yOffset = config.getTagYOffset();
            renderFloatingText(tagText, matrices, vertexConsumers, light, textRenderer,
                    dispatcher, yOffset, config.getTagScale(), config.isTagShadow());
        }

        // ── Render relation indicator ───────────────────────────────────
        if (hasRelation) {
            if (relation.getType() == RelationType.KOS && config.isShowKosIndicator()) {
                // Big red K.O.S.
                Text kosText = Text.literal("K.O.S.")
                        .setStyle(Style.EMPTY.withColor(Formatting.DARK_RED).withBold(true));

                float kosOffset = hasTag ? config.getTagYOffset() + 0.35f : 0.35f;
                renderFloatingText(kosText, matrices, vertexConsumers, light, textRenderer,
                        dispatcher, kosOffset, 1.0f, true);

            } else if (config.isShowRelationIndicator()) {
                Formatting color = relation.getType() == RelationType.ALLY
                        ? Formatting.GREEN : Formatting.RED;
                Text relText = Text.literal(relation.getType().getDisplayName())
                        .formatted(color);

                float relOffset = hasTag ? config.getTagYOffset() + 0.3f : 0.3f;
                renderFloatingText(relText, matrices, vertexConsumers, light, textRenderer,
                        dispatcher, relOffset, 0.65f, true);
            }
        }
    }

    private static void renderFloatingText(Text text, MatrixStack matrices,
                                           VertexConsumerProvider vertexConsumers, int light,
                                           TextRenderer textRenderer,
                                           EntityRenderDispatcher dispatcher,
                                           float yOffset, float scale, boolean shadow) {
        matrices.push();

        // Position above the player's nametag
        float baseHeight = 2.3f + yOffset;
        matrices.translate(0.0, baseHeight, 0.0);

        // Face the camera
        matrices.multiply(dispatcher.getRotation());

        // Scale
        float finalScale = -0.025f * scale;
        matrices.scale(finalScale, finalScale, finalScale);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float textWidth = textRenderer.getWidth(text);
        float x = -textWidth / 2.0f;

        // Background
        int bgColor = (int) (MinecraftClient.getInstance().options.getTextBackgroundOpacity(0.25f) * 255.0f) << 24;

        // Render text
        if (shadow) {
            textRenderer.draw(text, x, 0, 0xFFFFFFFF, true, matrix, vertexConsumers,
                    TextRenderer.TextLayerType.NORMAL, bgColor, light);
        } else {
            textRenderer.draw(text, x, 0, 0xFFFFFFFF, false, matrix, vertexConsumers,
                    TextRenderer.TextLayerType.NORMAL, bgColor, light);
        }

        matrices.pop();
    }
}

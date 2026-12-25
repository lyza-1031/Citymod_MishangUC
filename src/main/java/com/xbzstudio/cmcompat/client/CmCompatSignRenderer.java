package com.xbzstudio.cmcompat.client;

import com.xbzstudio.citymod.block.genericblocks.GenericSignBlock;
import com.xbzstudio.citymod.block.genericblocks.GenericMetalBlock;
import com.xbzstudio.cmcompat.CmCompatBlockEntities;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import pers.solid.mishang.uc.screen.WallSignBlockEditScreen;
import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.shape.VoxelShape;
import pers.solid.mishang.uc.blockentity.CmCompatWallSignBlockEntity;
import pers.solid.mishang.uc.text.TextContext;

/**
 * Renders MishangUC text on Citymod sign blocks.
 *
 * <p>MishangUC's own {@code WallSignBlockEntityRenderer} reads {@code WallSignBlock.FACING}/{@code ROTATION}
 * properties, which Citymod's blocks do not have, so it cannot be reused. This renderer works from the block's
 * outline shape instead: the text is drawn on both faces of the sign's plate so it is visible no matter which
 * way the model is oriented.
 */
public final class CmCompatSignRenderer implements BlockEntityRenderer<CmCompatWallSignBlockEntity> {
    private final TextRenderer textRenderer;
    private boolean logFirstPlate = net.fabricmc.loader.api.FabricLoader.getInstance().isDevelopmentEnvironment();
    private boolean logFirstText = logFirstPlate;

    public CmCompatSignRenderer(BlockEntityRendererFactory.Context ctx) {
        this.textRenderer = ctx.getTextRenderer();
    }

    public static void register() {
        BlockEntityRendererRegistry.register(CmCompatBlockEntities.CITYMOD_ROAD_SIGN, CmCompatSignRenderer::new);
    }

    @Override
    public void render(CmCompatWallSignBlockEntity entity, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light, int overlay) {
        BlockState state = entity.getCachedState();
        if (logFirstPlate && entity.isAutoSign()) {
            com.xbzstudio.cmcompat.CmCompat.LOGGER.info("Autosign renderer active at {}", entity.getPos());
            logFirstPlate = false;
        }
        var texts = visibleTexts(entity);
        if (texts.isEmpty()) return;
        if (entity.glowing) light = 15728880;

        // Match MishangUC: local +Z faces the viewer. The sign face is at -6
        // pixels from center, with the inner corner patches at -5.98.
        if (entity.isAutoSign()) {
            Direction front = state.get(net.minecraft.block.HorizontalFacingBlock.FACING);
            if (logFirstText && texts.get(0) != null && texts.get(0).text != null) {
                com.xbzstudio.cmcompat.CmCompat.LOGGER.info("Autosign drawing {} line(s) facing {} at Z={}", texts.size(), front, texts.get(0).offsetZ);
                logFirstText = false;
            }
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-front.asRotation()));
            matrices.scale(1 / 16f, -1 / 16f, 1 / 16f);
            // Keep legacy Z=1.5 just in front of the patches; Z=2 is 0.5 px farther out.
            matrices.translate(0, 0, -7.44);
            drawTexts(entity, matrices, vertexConsumers, light, 16, entity.getHeight(), false);
            matrices.pop();
            return;
        }
        Direction facing;
        if (state.getBlock() instanceof GenericSignBlock sign && state.contains(GenericSignBlock.FACING)) {
            facing = state.get(GenericSignBlock.FACING);
        } else if (state.getBlock() instanceof GenericMetalBlock metal && state.contains(GenericMetalBlock.FACING)) {
            facing = state.get(GenericMetalBlock.FACING);
        } else {
            // A whitelisted block whose state has no FACING property: nothing sensible to render on.
            return;
        }
        Box box;
        VoxelShape shape = state.getOutlineShape(entity.getWorld(), entity.getPos());
        if (shape.isEmpty()) {
            box = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        } else {
            box = shape.getBoundingBox();
        }

        double centerY = box.getCenter().y;
        // TextContext.draw uses pixel-sized coordinates (16 pixels per block), like MishangUC's renderer.
        float textWidth = 16.0f;
        float textHeight = entity.getHeight();
        // Glyphs face local -Z, so point that normal outward from the plate.
        float rotation = -facing.asRotation();
        // Citymod models display their front on the side opposite FACING.
        double fx = -facing.getOffsetX();
        double fz = -facing.getOffsetZ();

        // Front face: the outward face of the outline box.
        matrices.push();
        matrices.translate(
                (fx == 0 ? box.getCenter().x : fx > 0 ? box.maxX : box.minX) + fx * 0.02,
                centerY,
                (fz == 0 ? box.getCenter().z : fz > 0 ? box.maxZ : box.minZ) + fz * 0.02);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation));
        matrices.scale(1 / 16f, -1 / 16f, 1 / 16f);
        drawTexts(entity, matrices, vertexConsumers, light, textWidth, textHeight, false);
        matrices.pop();

        if (com.xbzstudio.cmcompat.CitymodRoadSigns.isDoubleSided(state.getBlock())) {
            matrices.push();
            matrices.translate(
                (fx == 0 ? box.getCenter().x : fx > 0 ? box.minX : box.maxX) - fx * 0.02,
                centerY,
                (fz == 0 ? box.getCenter().z : fz > 0 ? box.minZ : box.maxZ) - fz * 0.02);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation + 180.0f));
            matrices.scale(1 / 16f, -1 / 16f, 1 / 16f);
            drawTexts(entity, matrices, vertexConsumers, light, textWidth, textHeight, true);
            matrices.pop();
        }

    }

    /** Read the active editor directly; chunk updates may replace its world entity. */
    private List<TextContext> visibleTexts(CmCompatWallSignBlockEntity entity) {
        if (MinecraftClient.getInstance().currentScreen instanceof WallSignBlockEditScreen screen
                && screen.entity instanceof CmCompatWallSignBlockEntity entity0
                && entity0.getWorld() == entity.getWorld()
                && entity0.getPos().equals(entity.getPos())
                && screen.textFieldListWidget != null) {
            return screen.textFieldListWidget.getTextContexts();
        }
        return entity.textContexts;
    }

    private void drawTexts(CmCompatWallSignBlockEntity entity, MatrixStack matrices,
                           VertexConsumerProvider vertexConsumers, int light, float width, float height,
                           boolean back) {
        for (TextContext textContext : visibleTexts(entity)) {
            if (textContext != null) {
                // Keep glyph orientation and rotations; mirror only its position.
                matrices.push();
                try {
                    if (back) matrices.translate(-2.0f * textContext.offsetX, 0, 0);
                    textContext.draw(textRenderer, matrices, vertexConsumers, light, width, height);
                } finally {
                    matrices.pop();
                }
            }
        }
    }
}








package dev.conductivity;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class AnalyzerScreen extends Screen {
    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 240;

    private final AnalysisPayload payload;
    private final EntityRenderState renderState;
    private float rotation;
    private int scroll;
    private int maxScroll;

    public AnalyzerScreen(AnalysisPayload payload) {
        super(Component.literal("Анализатор частиц"));
        this.payload = payload;
        this.renderState = createRenderState(payload);
    }

    private static EntityRenderState createRenderState(AnalysisPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return null;
        Entity entity = null;
        if ("block".equals(payload.kind()) && payload.blockState() != null) {
            BlockState state = NbtUtils.readBlockState(minecraft.level.holderLookup(Registries.BLOCK), payload.blockState());
            FallingBlockEntity fallingBlock = new FallingBlockEntity(EntityTypes.FALLING_BLOCK, minecraft.level);
            BlockPos modelPos = minecraft.player == null ? BlockPos.ZERO : minecraft.player.blockPosition();
            fallingBlock.recreateFromPacket(new ClientboundAddEntityPacket(
                    1, java.util.UUID.randomUUID(), modelPos.getX() + 0.5, modelPos.getY(), modelPos.getZ() + 0.5,
                    0, 0, EntityTypes.FALLING_BLOCK, Block.getId(state), Vec3.ZERO, 0));
            entity = fallingBlock;
        } else if (payload.entityId() != null) {
            entity = minecraft.level.getEntity(payload.entityId());
        }
        if (entity == null) return null;
        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
        var renderer = dispatcher.getRenderer(entity);
        if (renderer == null) return null;
        EntityRenderState state = renderer.createRenderState(entity, 1.0f);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        return state;
    }

    @Override
    public void tick() {
        super.tick();
        rotation += 0.02f;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xC0101010);
        graphics.outline(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF606060);
        graphics.centeredText(this.font, payload.title(), left + PANEL_WIDTH / 2, top + 10, 0xFF55FF55);

        int modelX = left + 10;
        int modelY = top + 32;
        int modelSize = 100;
        if (renderState != null) {
            Quaternionf rotationZ = new Quaternionf().rotateZ((float) Math.PI);
            Quaternionf rotationX = new Quaternionf().rotateX(0.35f);
            Quaternionf spin = new Quaternionf().rotateY(rotation);
            rotationZ.mul(spin);
            graphics.entity(renderState, partialTick,
                    new Vector3f(0, -renderState.boundingBoxHeight / 2.0f, 0),
                    rotationZ, rotationX, modelX, modelY, modelSize, modelSize);
        } else {
            graphics.centeredText(this.font, Component.literal("Модель недоступна"),
                    modelX + modelSize / 2, modelY + modelSize / 2, 0xFFAAAAAA);
        }

        int textX = left + 120;
        int textY = top + 32;
        int textWidth = PANEL_WIDTH - 130;
        int textHeight = PANEL_HEIGHT - 42;
        int y = textY - scroll;
        maxScroll = 0;
        for (int i = 0; i < payload.lines().size(); i++) {
            Component line = payload.lines().get(i);
            int color = i == payload.descriptionLine() && payload.descriptionMissing()
                    ? 0xFF555555 : 0xFFFFFFFF;
            for (FormattedCharSequence wrapped : this.font.split(line, textWidth)) {
                if (y >= textY && y + this.font.lineHeight <= textY + textHeight) {
                    graphics.text(this.font, wrapped, textX, y, color);
                }
                y += this.font.lineHeight + 2;
            }
        }
        maxScroll = Math.max(0, y - (textY + textHeight) + scroll);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (scrollY * 12)));
        return true;
    }
}

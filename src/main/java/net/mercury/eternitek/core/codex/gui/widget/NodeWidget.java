package net.mercury.eternitek.core.codex.gui.widget;

import net.mercury.eternitek.core.EternitekCore;
import net.mercury.eternitek.core.codex.research.Node;
import net.mercury.eternitek.core.registry.EternitekSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class NodeWidget extends AbstractWidget {

    private final Node node;

    private int offX;
    private int offY;

    public NodeWidget(Node node) {
        super(node.position().x - 12, node.position().y - 14, 24, 26, node.tooltip().getFirst());
        this.node = node;
        this.offX = 0;
        this.offY = 0;
    }

    public void updateOffset(int x, int y) {
        this.offX = x;
        this.offY = y;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {

        int x = getX() + this.offX;
        int y = getY() + this.offY;

        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                EternitekCore.id("raised_box"),
                x, y,
                24, 26
        );

        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                this.node.icon(),
                x + 4, y + 4,
                0, 0,
                16, 16,
                16, 16
        );

    }

    public void extractTooltipRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        if (!isMouseOver(mouseX, mouseY)) return;
        graphics.tooltip(
                Minecraft.getInstance().font,
                this.node.tooltip().stream()
                        .map(Component::getVisualOrderText)
                        .map(ClientTooltipComponent::create)
                        .collect(Collectors.toList()),
                mouseX, mouseY,
                DefaultTooltipPositioner.INSTANCE,
                null
        );
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        int x = getX() + offX;
        int y = getY() + offY;
        return (x <= mouseX && mouseX <= (x + width)) &&
                (y <= mouseY && mouseY <= (y + height));
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        soundManager.play(SimpleSoundInstance.forUI(EternitekSounds.BUTTON_PRESS, 1.0F));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {

    }

    public Node node() {
        return this.node;
    }

    public Identifier id() {
        return this.node.id();
    }

    public List<Identifier> children() {
        return this.node.children();
    }

}

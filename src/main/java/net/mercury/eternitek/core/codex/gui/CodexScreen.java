package net.mercury.eternitek.core.codex.gui;

import com.mojang.blaze3d.platform.Window;
import net.mercury.eternitek.core.EternitekCore;
import net.mercury.eternitek.core.codex.gui.widget.NodeWidget;
import net.mercury.eternitek.core.codex.gui.widget.QuestWidget;
import net.mercury.eternitek.core.codex.research.Node;
import net.mercury.eternitek.core.codex.research.Tree;
import net.mercury.eternitek.core.registry.EternitekRegistries;
import net.mercury.eternitek.core.util.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2i;

import javax.swing.text.html.Option;
import java.awt.*;
import java.lang.ref.Reference;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CodexScreen extends Screen {

    private final Tree tree;
    private final List<NodeWidget> nodes;

    protected int offX;
    protected int offY;

    public CodexScreen(Identifier id) {

        super(Component.empty());
        Window window = Minecraft.getInstance().getWindow();
        offX = window.getGuiScaledWidth() / 2;
        offY = window.getGuiScaledHeight() / 2;

        Optional<Holder.Reference<Tree>> ref = minecraft.player.registryAccess().get(ResourceKey.create(EternitekRegistries.RESEARCH_KEY, id));
        if (ref.isEmpty()) {
            tree = new Tree(id.toString(), id, Map.of());
            nodes = List.of();
            return;
        }

        tree = ref.get().value();
        nodes = tree.nodes()
                .values()
                .stream()
                .map(NodeWidget::new)
                .toList();

    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {

        graphics.fill(0, 0, width, height, 0xFF404252);

        Matrix3x2fStack matrices = graphics.pose();

        matrices.pushMatrix();

        matrices.translate(offX, offY);

        for (NodeWidget widget : this.nodes) {

            for (Identifier id : widget.children()) {

                if (!this.tree.nodes().containsKey(id)) continue;

                Node parent = widget.node();
                Node child = this.tree.nodes().get(id);

                Vector2i start = parent.position();
                Vector2i end = child.position();

                RenderHelper.nodeLine(
                        graphics,
                        start, end,
                        0xFF777986
                );

            }

        }

        matrices.popMatrix();

        for (NodeWidget node : this.nodes) {
            node.updateOffset(offX, offY);
            node.extractRenderState(graphics, mouseX, mouseY, a);
        }

        for (NodeWidget node : this.nodes) {
            node.extractTooltipRenderState(graphics, mouseX, mouseY, a);
        }

    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {

        if (event.button() != 0) return super.mouseDragged(event, dx, dy);

        offX += (int) dx;
        offY += (int) dy;

        return super.mouseDragged(event, dx, dy);

    }

}

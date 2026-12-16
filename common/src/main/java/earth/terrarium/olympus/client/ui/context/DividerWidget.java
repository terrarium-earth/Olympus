package earth.terrarium.olympus.client.ui.context;

import earth.terrarium.olympus.client.components.base.BaseWidget;
import earth.terrarium.olympus.client.ui.UIConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import org.jetbrains.annotations.NotNull;

public class DividerWidget extends BaseWidget {

    public DividerWidget() {
        super(0, 2);
    }

    @Override
    protected void extractWidgetRenderState(@NotNull GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, UIConstants.LIST_ENTRY.get(true, false), this.getX(), this.getY(), this.getWidth(), this.getHeight());
    }
}

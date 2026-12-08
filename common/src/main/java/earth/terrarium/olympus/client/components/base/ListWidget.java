package earth.terrarium.olympus.client.components.base;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import earth.terrarium.olympus.client.components.base.renderer.WidgetRenderer;
import earth.terrarium.olympus.client.components.base.renderer.WidgetRendererContext;
import earth.terrarium.olympus.client.ui.UIConstants;
import earth.terrarium.olympus.client.utils.GuiGraphicsHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ListWidget extends BaseParentWidget {

    private static final Identifier SCROLLBAR = UIConstants.id("lists/scroll/bar");
    private static final Identifier SCROLLBAR_THUMB = UIConstants.id("lists/scroll/thumb");

    protected final List<AbstractWidget> items = new ArrayList<>();

    protected double scroll = 0;
    protected int lastHeight = 0;
    protected boolean scrolling = false;
    protected int gap = 0;
    protected int overScroll = 0;

    protected int scrollWidth = 6;
    protected int scrollbarGap = 2;

    protected boolean autoFocus = true;

    protected WidgetRenderer<ListWidget> scrollbarRenderer = (graphics, context, _) -> {
        var widget = context.getWidget();
        int scrollBarHeight = (int) ((widget.getHeight() / (double) widget.getContentHeight()) * widget.getHeight());
        int scrollBarY = context.getY() + Math.round(((float) widget.getScroll() / (float) widget.getContentHeight()) * context.getHeight());

        graphics.blitSprite(
                GuiPipeline.TEXTURED,
                SCROLLBAR,
                context.getX() + (context.getWidth() - 2) / 2,
                context.getY(),
                context.getWidth() - 4,
                context.getHeight()
        );

        graphics.blitSprite(
                GuiPipeline.TEXTURED,
                SCROLLBAR_THUMB,
                context.getX(),
                scrollBarY,
                context.getWidth(),
                scrollBarHeight
        );
    };

    public ListWidget(int width, int height) {
        super(width, height);
    }

    public void update(@Nullable ListWidget old) {
        if (old == null) return;
        if (this.items.size() != old.items.size()) return;
        if (this.height != old.height) return;
        updateLastHeight();
        if (this.lastHeight != old.lastHeight) return;

        this.scroll = old.scroll;
        this.scrolling = old.scrolling;
    }

    @Override
    public void clear() {
        super.clear();
        this.items.clear();
    }

    public void set(List<? extends AbstractWidget> items) {
        this.items.clear();
        this.items.addAll(items);
        updateScrollBar();
    }

    public void add(AbstractWidget item) {
        items.add(item);
        updateScrollBar();
    }

    @Override
    public @NotNull List<AbstractWidget> children() {
        return items;
    }

    @Override
    protected void extractWidgetRenderState(@NotNull GuiGraphicsExtractor graphics) {
        boolean showsScrollBar = this.lastHeight > this.height;
        int actualWidth = getWidth() - (showsScrollBar ? getScrollbarThumbWidth() + getScrollbarPadding() * 2 : 0);

        if (GuiGraphicsHelper.enableScissor(graphics, getX(), getY(), getX() + actualWidth, getY() + this.height)) {
            int y = this.getY() - (int) scroll;
            this.lastHeight = 0;

            boolean canHoverItems = this.isHovered && graphics.containsPointInScissor(graphics.mouseX(), graphics.mouseY());

            for (AbstractWidget item : items) {
                item.setWidth(actualWidth);
                item.setX(getX());
                item.setY(y);

                Runnable runnable = () -> {
                    item.extractRenderState(graphics);
                };
                if (canHoverItems) {
                    runnable.run();
                } else {
                    graphics.extractWithoutMouse(runnable);
                }
                y += item.getHeight() + gap;
                this.lastHeight += item.getHeight() + gap;
            }

            graphics.disableScissor();
        }

        if (this.lastHeight > this.height) {
            this.scrollbarRenderer.render(graphics, new WidgetRendererContext<>(this, graphics).setWidth(scrollWidth).setHeight(getHeight() - scrollbarGap * 2).setY(getY() + scrollbarGap).setX(this.getX() + this.getWidth() - scrollWidth - scrollbarGap));
        }

        if (this.isMouseOverScrollBar(graphics.mouseX(), graphics.mouseY())) {
            graphics.requestCursor(CursorTypes.RESIZE_NS);
        }
    }

    public int getScrollbarThumbWidth() {
        return scrollWidth;
    }

    public int getScrollbarPadding() {
        return scrollbarGap;
    }

    @Override
    public boolean mouseDragged(@NotNull MouseButtonEvent event, double dragX, double dragY) {
        if (this.scrolling) {
            this.moveTo(event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.scroll = Math.clamp(this.scroll - scrollY * 10, 0, Math.max(0, this.lastHeight - this.height));
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean bl) {
        if (isMouseOverScrollBar(event.x(), event.y())) {
            this.scrolling = true;
            this.moveTo(event.y());
            return true;
        }
        return super.mouseClicked(event, bl);
    }

    @Override
    public boolean mouseReleased(@NotNull MouseButtonEvent event) {
        if (event.input() == InputConstants.MOUSE_BUTTON_LEFT) {
            this.scrolling = false;
        }
        return super.mouseReleased(event);
    }

    private void moveTo(double mouseY) {
        var top = getY() + this.scrollbarGap;
        var bottom = getY() + getHeight() - this.scrollbarGap;
        var percent = (mouseY - top) / (bottom - top);

        this.scroll = Math.clamp(
                (this.lastHeight - this.height) * percent,
                0, Math.max(0, this.lastHeight - this.height)
        );
    }

    private boolean isMouseOverScrollBar(double mouseX, double mouseY) {
        if (this.lastHeight > this.height) {
            int scrollBarX = this.getX() + this.width - getScrollbarThumbWidth() - getScrollbarPadding();
            return mouseX >= scrollBarX && mouseX <= scrollBarX + getScrollbarThumbWidth() && mouseY >= this.getY() && mouseY <= this.getY() + this.height;
        }
        return false;
    }

    private void updateLastHeight() {
        boolean showsScrollBar = this.lastHeight > this.height;
        int actualWidth = getWidth() - (showsScrollBar ? getScrollbarThumbWidth() + getScrollbarPadding() * 2 : 0);

        this.lastHeight = 0;
        int y = this.getY() - (int) scroll;
        for (AbstractWidget item : items) {
            item.setWidth(actualWidth);
            item.setX(getX());
            item.setY(y);
            this.lastHeight += item.getHeight();
            y += item.getHeight();
        }
    }

    @Override
    public void setFocused(@Nullable GuiEventListener focused) {
        super.setFocused(focused);

        if (focused instanceof AbstractWidget widget && this.autoFocus) {
            var isPastBottom = widget.getBottom() > this.getBottom();
            var isBeforeTop = widget.getY() < this.getY();

            if (isPastBottom && !isBeforeTop) {
                this.scroll = Math.min(this.scroll + widget.getBottom() - this.getBottom(), this.lastHeight - this.height);
            } else if (isBeforeTop && !isPastBottom) {
                this.scroll = Math.max(this.scroll - this.getY() + widget.getY(), 0);
            }
        }
    }

    protected void updateScrollBar() {
        updateLastHeight();
        this.scroll = Math.clamp(this.scroll, 0, Math.max(0, this.lastHeight - this.height + this.overScroll));
    }

    public boolean isScrolling() {
        return this.scrolling;
    }

    @Override
    public void setWidth(int width) {
        super.setWidth(width);
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getContentHeight() {
        return this.lastHeight;
    }

    public int getScroll() {
        return (int) this.scroll;
    }

    public ListWidget withGap(int gap) {
        this.gap = gap;
        return this;
    }

    public ListWidget withOverScroll(int overScroll) {
        this.overScroll = overScroll;
        return this;
    }

    public ListWidget withScrollbarRenderer(WidgetRenderer<ListWidget> scrollbarRenderer) {
        this.scrollbarRenderer = scrollbarRenderer;
        return this;
    }

    public ListWidget withScrollWidth(int scrollWidth) {
        this.scrollWidth = scrollWidth;
        return this;
    }

    public ListWidget withScrollGap(int gap) {
        this.scrollbarGap = gap;
        return this;
    }

    public ListWidget withAutoFocus(boolean autoFocus) {
        this.autoFocus = autoFocus;
        return this;
    }
}
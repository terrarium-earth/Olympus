package earth.terrarium.olympus.client.pipelines.pips;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import earth.terrarium.olympus.client.pipelines.RoundedRectangle;
import earth.terrarium.olympus.client.pipelines.renderer.PipelineSubmit;
import earth.terrarium.olympus.client.pipelines.uniforms.RoundedRectangleUniform;
import earth.terrarium.olympus.client.utils.GuiGraphicsHelper;
import earth.terrarium.olympus.client.utils.PipPipelineHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.util.ARGB;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;
import org.joml.Vector4f;
import org.jspecify.annotations.NonNull;

import java.util.function.Supplier;

public class RoundedRectanglePIPRenderer extends PictureInPictureRenderer<RoundedRectanglePIPRenderer.State> implements PipPipelineHelper {

    private State lastState;

    @Override
    public @NotNull Class<State> getRenderStateClass() {
        return RoundedRectanglePIPRenderer.State.class;
    }

    @Override
    protected boolean textureIsReadyToBlit(State state) {
        return this.lastState != null && this.lastState.equals(state);
    }

    @Override
    public GuiPipeline olympus$pipelineOverride() {
        return GuiPipeline.TEXTURED;
    }

    @Override
    protected void renderToTexture(
        State state,
        @NonNull PoseStack poseStack,
        @NonNull SubmitNodeCollector submitNodeCollector) {
        var bounds = state.bounds;

        float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        float scaledWidth = (bounds.width() - state.borderWidth() * 2) * scale;
        float scaledHeight = (bounds.height() - state.borderWidth() * 2) * scale;

        PipelineSubmit.builder(RoundedRectangle.PIPELINE).vertices(
            DefaultVertexFormat.POSITION_COLOR, PrimitiveTopology.QUADS, bufferBuilder -> {
                bufferBuilder.addVertex(0f, 0f, 0f).setColor(state.color());
                bufferBuilder.addVertex(0f, scaledHeight, 0f).setColor(state.color());
                bufferBuilder.addVertex(scaledWidth, scaledHeight, 0f).setColor(state.color());
                bufferBuilder.addVertex(scaledWidth, 0f, 0f).setColor(state.color());
            }).uniform(
            RoundedRectangleUniform.STORAGE, RoundedRectangleUniform.of(
                new Vector4f(
                    ARGB.redFloat(state.borderColorTopLeft()),
                    ARGB.greenFloat(state.borderColorTopLeft()),
                    ARGB.blueFloat(state.borderColorTopLeft()),
                    ARGB.alphaFloat(state.borderColorTopLeft())),
                new Vector4f(
                    ARGB.redFloat(state.borderColorTopRight()),
                    ARGB.greenFloat(state.borderColorTopRight()),
                    ARGB.blueFloat(state.borderColorTopRight()),
                    ARGB.alphaFloat(state.borderColorTopRight())),
                new Vector4f(
                    ARGB.redFloat(state.borderColorBottomLeft()),
                    ARGB.greenFloat(state.borderColorBottomLeft()),
                    ARGB.blueFloat(state.borderColorBottomLeft()),
                    ARGB.alphaFloat(state.borderColorBottomLeft())),
                new Vector4f(
                    ARGB.redFloat(state.borderColorBottomRight()),
                    ARGB.greenFloat(state.borderColorBottomRight()),
                    ARGB.blueFloat(state.borderColorBottomRight()),
                    ARGB.alphaFloat(state.borderColorBottomRight())),
                new Vector4f(state.borderRadius()),
                state.borderWidth(),
                new Vector2f(scaledWidth - state.borderWidth() * 2, scaledHeight - state.borderWidth() * 2),
                new Vector2f(scaledWidth / 2f, scaledHeight / 2f),
                scale)).submit(submitNodeCollector);


        this.lastState = state;
    }

    @Override
    protected @NotNull String getTextureLabel() {
        return "olympus_rounded_rectangle";
    }

    public record State(
            int x0, int y0, int x1, int y1,
            int color,
            int borderColorTopLeft, int borderColorTopRight,
            int borderColorBottomLeft, int borderColorBottomRight,
            int borderRadius, int borderWidth,
            Matrix3x2f pose, ScreenRectangle scissorArea, ScreenRectangle bounds
    ) implements OlympusPictureInPictureRenderState<State> {

        public State(
                GuiGraphicsExtractor graphics,
                int x, int y, int width, int height,
                int color,
                int borderColorTopLeft, int borderColorTopRight,
                int borderColorBottomLeft, int borderColorBottomRight,
                int borderRadius, int borderWidth
        ) {
            this(
                    x, y, x + width, y + height,
                    color, borderColorTopLeft, borderColorTopRight, borderColorBottomLeft, borderColorBottomRight,
                    borderRadius, borderWidth,
                    new Matrix3x2f(graphics.pose()), GuiGraphicsHelper.getLastScissor(graphics),
                    OlympusPictureInPictureRenderState.getRelativeBounds(
                            graphics,
                            x, y,
                            x + width + borderWidth * 2, y + height + borderWidth * 2
                    )
            );
        }

        @Override
        public float scale() {
            return 1f;
        }

        @Override
        public Supplier<PictureInPictureRenderer<State>> getFactory() {
            return RoundedRectanglePIPRenderer::new;
        }
    }
}

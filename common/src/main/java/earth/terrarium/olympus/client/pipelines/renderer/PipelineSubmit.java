package earth.terrarium.olympus.client.pipelines.renderer;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public record PipelineSubmit(
        RenderPipeline pipeline,
        Consumer<VertexConsumer> meshBuilder,
        VertexFormat format,
        PrimitiveTopology primitiveTopology,
        int color,
        TextureSetup textures,
        Consumer<RenderPass> options
) implements SubmitNode {
    public static PipelineSubmitBuilder builder(RenderPipeline pipeline) {
        return new PipelineSubmitBuilder(pipeline);
    }

    @Override
    public @NonNull FeatureRendererType<? extends SubmitNode> featureType() {
        return PipelineSubmitFeatureRenderer.TYPE;
    }

}
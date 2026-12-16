package earth.terrarium.olympus.mixins;

import earth.terrarium.olympus.client.fabric.OlympusFabricClient;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPipelines.class)
public class RenderPipelinesMixin {

    @Inject(method = "<clinit>", at = @At(
        value = "FIELD",
        target = "Lnet/minecraft/client/renderer/pipeline/RenderPipelines;STATIC_PIPELINES_TO_PRECOMPILE:Ljava/util/Set;",
        opcode = Opcodes.PUTSTATIC
    ))
    private static void addCustomPipelines(CallbackInfo ci) {
        OlympusFabricClient.registerPipelines();
    }

}

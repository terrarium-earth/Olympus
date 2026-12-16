package earth.terrarium.olympus.client.utils;

import net.minecraft.client.gui.GuiPipeline;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface PipPipelineHelper {

    default GuiPipeline olympus$pipelineOverride() {
        return null;
    }

}

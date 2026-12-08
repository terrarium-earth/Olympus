package earth.terrarium.olympus.client.components.map;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

public class MapRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("olympus","dynamic_map");
    private final int scale;

    public MapRenderer(int[][] colors, int scale) {
        var textureManager = Minecraft.getInstance().getTextureManager();
        var image = new NativeImage(scale, scale, true);
        updateTexture(image, colors, scale);
        textureManager.registerProvider(TEXTURE, new ExternalTextureProvider(TextureResources.from2dImage(() -> "Olympus Map Texture", image)));
        this.scale = scale;
    }

    private void updateTexture(NativeImage texture, int[][] colors, int scale) {
        var nativeImage = texture;

        for (int i = 0; i < scale; i++) {
            for (int j = 0; j < scale; j++) {
                nativeImage.setPixel(i, j, colors[i][j]);
            }
        }
    }

    public int getScale() {
        return scale;
    }

    public void render(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.blit(TEXTURE, x, y, x + width, y + height, 0f, 1f, 0f, 1f);
    }
}
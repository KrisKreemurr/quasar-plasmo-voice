package su.plo.voice.client.mixin.accessor;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.mojang.blaze3d.pipeline.RenderPipeline;

@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsAccessor {
    @Invoker("innerBlit")
    void plasmovoice_innerBlit(net.minecraft.client.gui.GuiPipeline pipeline, Identifier textureLocation, int x0, int x1, int y0, int y1, float u0, float u1, float v0, float v1, int color);
}

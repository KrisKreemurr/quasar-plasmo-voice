package su.plo.lib.mod.client.render.shader;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import lombok.experimental.UtilityClass;
import net.minecraft.resources.Identifier;
import su.plo.lib.mod.client.ResourceLocationUtil;
import su.plo.lib.mod.client.compat.vulkan.VulkanCompat;


@UtilityClass
public class SolidColorShader {

    public static final Identifier LOCATION = ResourceLocationUtil.mod("core/position_tex_solid_color");
    public static final VertexFormat VERTEX_FORMAT = DefaultVertexFormat.POSITION_TEX_COLOR;


    public static boolean isAvailable() {
        if (VulkanCompat.hasVulkan()) return false;

        return true;
    }
}

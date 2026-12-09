package su.plo.lib.mod.client;

import lombok.experimental.UtilityClass;
import net.minecraft.SharedConstants;
import net.minecraft.util.Util;
import org.jetbrains.annotations.NotNull;

import com.mojang.blaze3d.Blaze3D;
import java.net.URI;

@UtilityClass
public class MinecraftUtil {

    public static void openUri(@NotNull String url) {
        Blaze3D.openUri(URI.create(url));
    }

    public static String getVersion() {
        return SharedConstants.getCurrentVersion().name();
    }
}

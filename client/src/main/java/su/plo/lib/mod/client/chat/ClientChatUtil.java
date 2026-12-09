package su.plo.lib.mod.client.chat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import su.plo.slib.api.chat.component.McTextComponent;
import lombok.NonNull;
import lombok.experimental.UtilityClass;
import net.minecraft.network.chat.Component;
import su.plo.lib.mod.client.render.RenderUtil;

@UtilityClass
public class ClientChatUtil {

    public static void setActionBar(@NonNull Component component) {
        Minecraft.getInstance().gui.hud.setOverlayMessage(
                component,
                false
        );
    }

    public static void setActionBar(@NonNull McTextComponent text) {
       setActionBar(RenderUtil.getTextConverter().convert(text));
    }

    public static void sendChatMessage(@NonNull McTextComponent text) {
        sendChatMessage(RenderUtil.getTextConverter().convert(text));
    }

    public static void sendChatMessage(@NonNull Component message) {
        LocalPlayer player = Minecraft.getInstance().player;

        Minecraft.getInstance().execute(() -> {
            player.sendSystemMessage(message);
        });
    }
}

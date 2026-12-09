package su.plo.voice.client.render;

import org.jetbrains.annotations.Nullable;
import su.plo.voice.client.render.voice.EntityVoiceIconState;

public interface EntityRenderStateAccessor {

    @Nullable EntityVoiceIconState plasmovoice_getEntityVoiceIconState();

    void plasmovoice_setEntityVoiceIcon(@Nullable EntityVoiceIconState entityVoiceIconState);
}

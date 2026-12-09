package su.plo.voice.client.mixin;

import net.minecraft.client.resources.SkinManager;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import su.plo.voice.client.render.cape.SkinManagerAccessor;

import java.io.File;

import com.mojang.authlib.minecraft.SessionService;

import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;
import java.util.concurrent.Executor;


import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.server.Services;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SkinManager.class)
public abstract class MixinSkinManager implements SkinManagerAccessor {

    @Unique
    private static File SKINS_DIRECTORY;
    @Inject(at = @At("RETURN"), method = "<init>")
    private void init(Path path, final Services services, SkinTextureDownloader skinTextureDownloader, Executor executor, CallbackInfo ci) {
        SKINS_DIRECTORY = path.toFile();
    }
    @NotNull
    @Override
    public File plasmovoice_skinsCacheFolder() {
        return SKINS_DIRECTORY;
    }

    @Shadow @Final private SkinTextureDownloader skinTextureDownloader;
    @Override
    public @NotNull SkinTextureDownloader plasmovoice_skinTextureDownloader() {
        return skinTextureDownloader;
    }

}

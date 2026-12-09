package su.plo.lib.mod.client.render.texture;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import su.plo.slib.api.entity.player.McGameProfile;

import java.util.UUID;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import com.mojang.authlib.services.ProfileResult;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.Optional;

import com.mojang.authlib.properties.PropertyMap;
import com.google.common.collect.Multimap;
import com.google.common.collect.LinkedHashMultimap;

public final class ModPlayerSkins {

    private static final Cache<UUID, Supplier<Identifier>> SKINS = CacheBuilder
            .newBuilder()
            .expireAfterAccess(15L, TimeUnit.SECONDS)
            .build();

    public static synchronized void loadSkin(
            @NotNull UUID playerId,
            @NotNull String nick,
            @NotNull ScheduledExecutorService backgroundExecutor
    ) {
        PlayerInfo playerInfo = Minecraft.getInstance().getConnection().getPlayerInfo(playerId);
        if (playerInfo != null) return;

        Supplier<Identifier> skinLocation = SKINS.getIfPresent(playerId);
        if (skinLocation != null) return;

        backgroundExecutor.execute(() -> {
            GameProfile profile = Optional.ofNullable(
                            Minecraft.getInstance()
                                    .services()
                                    .sessionService()
                                    .fetchProfile(playerId, false)
                    )
                    .map(ProfileResult::profile)
                    .orElse(new GameProfile(playerId, nick));

            SKINS.put(profile.id(), getInsecureSkinLocation(profile));
        });
    }

    public static synchronized void loadSkin(@NotNull McGameProfile gameProfile) {
        PlayerInfo playerInfo = Minecraft.getInstance().getConnection().getPlayerInfo(gameProfile.getId());
        if (playerInfo != null) return;

        Supplier<Identifier> skinLocation = SKINS.getIfPresent(gameProfile.getId());
        if (skinLocation != null) return;

        Multimap<String, Property> propertyMap = LinkedHashMultimap.create();

        gameProfile.getProperties().forEach((property) -> {
            propertyMap.put(property.getName(), new Property(
                    property.getName(),
                    property.getValue(),
                    property.getSignature()
            ));
        });

        GameProfile profile = new GameProfile(
                gameProfile.getId(),
                gameProfile.getName(),
                new PropertyMap(propertyMap)
        );

        skinLocation = getInsecureSkinLocation(profile);
        SKINS.put(gameProfile.getId(), skinLocation);
    }

    private static Supplier<Identifier> getInsecureSkinLocation(GameProfile gameProfile) {
        Supplier<PlayerSkin> skinSupplier = Minecraft.getInstance().getSkinManager().createLookup(gameProfile, false);
        return () -> {
            Identifier skinLocation = skinSupplier.get().body().texturePath();
            return skinLocation;
        };
    }

    public static synchronized @NotNull Identifier getSkin(@NotNull UUID playerId, @NotNull String nick) {
        PlayerInfo playerInfo = Minecraft.getInstance().getConnection().getPlayerInfo(playerId);
        if (playerInfo != null) {
            return playerInfo.getSkin().body().texturePath();
        }

        Supplier<Identifier> skinLocation = SKINS.getIfPresent(playerId);
        if (skinLocation != null) return skinLocation.get();

        return getDefaultSkin(playerId);
    }

    public static @NotNull Identifier getDefaultSkin(@NotNull UUID playerId) {
        return DefaultPlayerSkin.get(playerId).body().texturePath();
    }

    private ModPlayerSkins() {
    }
}

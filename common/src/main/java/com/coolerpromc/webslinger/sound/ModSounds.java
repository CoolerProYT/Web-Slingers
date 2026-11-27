package com.coolerpromc.webslinger.sound;

import com.coolerpromc.webslinger.platform.Services;
import com.coolerpromc.webslinger.platform.util.RegistryHandler;
import net.minecraft.sounds.SoundEvent;

public class ModSounds {
    public static final RegistryHandler<SoundEvent, SoundEvent> WEB_SHOOT = Services.REGISTRY.registerSoundEvent("web_shoot");
    public static final RegistryHandler<SoundEvent, SoundEvent> WEB_SWING = Services.REGISTRY.registerSoundEvent("web_swing");
    public static final RegistryHandler<SoundEvent, SoundEvent> WEB_EMPTY = Services.REGISTRY.registerSoundEvent("web_empty");
    public static final RegistryHandler<SoundEvent, SoundEvent> RELOAD = Services.REGISTRY.registerSoundEvent("reload");

    public static void load() {
    }
}

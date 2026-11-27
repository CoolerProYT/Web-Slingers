package com.coolerpromc.webslinger.client;

import com.coolerpromc.webslinger.Constants;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

import java.util.List;

public class ModKeyMappings {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Constants.id("web_slinger"));

    public static final KeyMapping SWING = new KeyMapping("key.webslinger.swing", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, CATEGORY);

    public static final KeyMapping RELOAD = new KeyMapping("key.webslinger.reload", InputConstants.Type.KEYBOARD, InputConstants.KEY_V, CATEGORY);

    public static final List<KeyMapping> ALL = List.of(SWING, RELOAD);
}

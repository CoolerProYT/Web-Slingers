package com.coolerpromc.webslinger.swing;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class SwingState {
    public @Nullable Vec3 anchor;
    public boolean zip;
    public long lineStartTick;
    public boolean dirty;
    public double zipLandY;
    public long zipLandUntil = -1;

    public void clear() {
        if (this.anchor != null) {
            this.anchor = null;
            this.dirty = true;
        }
    }
}

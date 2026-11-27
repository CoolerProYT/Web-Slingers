package com.coolerpromc.webslinger.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class ClientWebLines {
    private static final Map<Integer, Line> LINES = new HashMap<>();
    private static final Map<Integer, Boolean> LAST_RIGHT = new HashMap<>();

    public static class Line {
        public final Vec3 anchor;
        public final boolean zip;
        public final boolean right;
        public int age;

        public Line(Vec3 anchor, boolean zip, boolean right) {
            this.anchor = anchor;
            this.zip = zip;
            this.right = right;
        }
    }

    public static void onServerLine(int entityId, @Nullable Vec3 anchor, boolean zip) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.getId() == entityId) {
            return;
        }
        set(entityId, anchor, zip);
    }

    public static void set(int entityId, @Nullable Vec3 anchor, boolean zip) {
        if (anchor == null) {
            LINES.remove(entityId);
            return;
        }

        Line old = LINES.get(entityId);
        if (old == null || !old.anchor.equals(anchor) || old.zip != zip) {
            boolean right = !LAST_RIGHT.getOrDefault(entityId, true);
            LAST_RIGHT.put(entityId, right);
            LINES.put(entityId, new Line(anchor, zip, right));
        }
    }

    public static @Nullable Line get(int entityId) {
        return LINES.get(entityId);
    }

    public static Map<Integer, Line> all() {
        return LINES;
    }

    public static void tick(Minecraft minecraft) {
        if (minecraft.level == null) {
            clear();
            return;
        }

        LAST_RIGHT.keySet().removeIf(id -> minecraft.level.getEntity(id) == null);
        LINES.entrySet().removeIf(entry -> minecraft.level.getEntity(entry.getKey()) == null);
        LINES.values().forEach(line -> line.age++);
    }

    public static void clear() {
        LINES.clear();
        LAST_RIGHT.clear();
    }
}

package com.claudex;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public final class Scanner {
    public record Hit(Target target, Box box, Vec3d center, double dist) {}

    public static volatile List<Hit> hits = List.of();
    private static final int CAP_PER_TARGET = 40;

    public static void scan(MinecraftClient mc) {
        ClientWorld w = mc.world;
        if (w == null || mc.player == null || Config.enabled.isEmpty()) { hits = List.of(); return; }
        Vec3d me = mc.player.getPos();
        BlockPos c = mc.player.getBlockPos();
        int r = Config.radius;
        List<Hit> found = new ArrayList<>();
        BlockPos.Mutable m = new BlockPos.Mutable();
        int minY = w.getBottomY(), maxY = w.getTopY() - 1;

        for (int x = -r; x <= r; x++) for (int y = -r; y <= r; y++) for (int z = -r; z <= r; z++) {
            int by = c.getY() + y;
            if (by < minY || by > maxY) continue;
            m.set(c.getX() + x, by, c.getZ() + z);
            var s = w.getBlockState(m);
            if (s.isAir()) continue;
            for (Target t : Config.enabled) {
                if (t.matchesBlock(s)) {
                    Vec3d ctr = Vec3d.ofCenter(m);
                    found.add(new Hit(t, new Box(m), ctr, ctr.distanceTo(me)));
                    break;
                }
            }
        }
        if (Config.enabled.contains(Target.FOOD)) {
            for (Entity e : w.getEntities()) {
                if (Target.FOOD.matchesEntity(e) && e.squaredDistanceTo(me) <= (double) r * r) {
                    found.add(new Hit(Target.FOOD, e.getBoundingBox(), e.getPos().add(0, e.getHeight() / 2, 0), e.getPos().distanceTo(me)));
                }
            }
        }
        found.sort(Comparator.comparingDouble(Hit::dist));
        EnumMap<Target, Integer> count = new EnumMap<>(Target.class);
        List<Hit> out = new ArrayList<>();
        for (Hit h : found) {
            int n = count.merge(h.target(), 1, Integer::sum);
            if (n <= CAP_PER_TARGET) out.add(h);
        }
        hits = out;
    }
    private Scanner() {}
}

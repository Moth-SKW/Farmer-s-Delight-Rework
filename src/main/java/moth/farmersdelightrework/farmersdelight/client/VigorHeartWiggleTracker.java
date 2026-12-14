package moth.farmersdelightrework.farmersdelight.client;

import net.minecraft.util.math.random.Random;

import java.util.Arrays;

public final class VigorHeartWiggleTracker {
    private static int[] offsets = new int[0];

    private VigorHeartWiggleTracker() {}

    public static void update(int normalHeartSlots, int totalHeartSlots, boolean wiggle, Random random) {
        if (offsets.length != normalHeartSlots) {
            offsets = new int[normalHeartSlots];
        } else {
            Arrays.fill(offsets, 0);
        }
        if (!wiggle) {
            return;
        }

        for (int slot = totalHeartSlots - 1; slot >= 0; slot--) {
            int offset = random.nextInt(2);
            if (slot < normalHeartSlots) {
                offsets[slot] = offset;
            }
        }
    }

    public static int offsetFor(int slot) {
        return slot >= 0 && slot < offsets.length ? offsets[slot] : 0;
    }
}

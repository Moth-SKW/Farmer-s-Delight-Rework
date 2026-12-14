package moth.farmersdelightrework.farmersdelight.client;

public final class FarmersDelightHudState {
    private static final long DAMAGE_FLASH_DURATION_NANOS = 600_000_000L;
    private static final long FLASH_HALF_PERIOD_NANOS = 100_000_000L;
    private static float vigorHealth;
    private static long flashUntilNanos;

    private FarmersDelightHudState() {}

    public static float vigorHealth() {
        return vigorHealth;
    }

    public static void setVigorHealth(float health, boolean flash) {
        vigorHealth = Math.max(0.0F, health);
        if (flash && vigorHealth > 0.0F) {
            flashUntilNanos = System.nanoTime() + DAMAGE_FLASH_DURATION_NANOS;
        }
    }

    public static boolean shouldFlashVigorHearts() {
        long remainingNanos = flashUntilNanos - System.nanoTime();
        return remainingNanos > 0L && remainingNanos / FLASH_HALF_PERIOD_NANOS % 2L == 0L;
    }
}

package dev.rootsandremedies.fishing;

/** Pure balancing helpers shared by the fishing mixin and regression tests. */
public final class AnglersBaitFishing {
    private AnglersBaitFishing() {
    }

    /** Reduces a positive, already Lure-adjusted waiting period by 35%, rounded up. */
    public static int reduceWaitingPeriod(int vanillaWaitingTicks) {
        if (vanillaWaitingTicks <= 0) {
            return vanillaWaitingTicks;
        }
        return Math.max(1, (int) (((long) vanillaWaitingTicks * 13 + 19) / 20));
    }
}

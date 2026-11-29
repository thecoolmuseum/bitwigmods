package io.github.ada.stepinputnext;

final class GateSettings {
    static final String[] KEYS = {"staccato", "normal", "slur"};
    static final int[] DEFAULTS = {50, 80, 100};

    private GateSettings() {}

    static int selected() {
        return Math.max(0, Math.min(2, StepInputHooks.MOD.settings().getInt("gate.preset", 1)));
    }

    static void select(int index) {
        StepInputHooks.MOD.settings().putInt("gate.preset", index);
    }

    static int percent(int index) {
        return Math.max(1, Math.min(100,
            StepInputHooks.MOD.settings().getInt("gate." + KEYS[index], DEFAULTS[index])));
    }

    static void setPercent(int index, double value) {
        StepInputHooks.MOD.settings().putInt("gate." + KEYS[index],
            Math.max(1, Math.min(100, (int) Math.round(value))));
    }

    static int currentPercent() {
        return percent(selected());
    }
}

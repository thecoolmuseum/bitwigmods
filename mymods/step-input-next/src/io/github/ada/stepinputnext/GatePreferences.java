package io.github.ada.stepinputnext;

import bml.preferences.Page;
import bml.preferences.PreferenceProvider;
import bml.preferences.Preferences;
import bml.preferences.Section;

public final class GatePreferences implements PreferenceProvider {
    @Override
    public void declare(Preferences preferences) {
        Section section = preferences.section(Page.RECORDING, "step_input_next", "Step Input Next");
        preferences.number("gate_staccato", "Staccato gate (%)", 1, 100).wholeNumbers()
            .in(section).value(() -> GateSettings.percent(0), v -> GateSettings.setPercent(0, v));
        preferences.number("gate_normal", "Normal gate (%)", 1, 100).wholeNumbers()
            .in(section).value(() -> GateSettings.percent(1), v -> GateSettings.setPercent(1, v));
        preferences.number("gate_slur", "Slur gate (%)", 1, 100).wholeNumbers()
            .in(section).value(() -> GateSettings.percent(2), v -> GateSettings.setPercent(2, v));
    }
}

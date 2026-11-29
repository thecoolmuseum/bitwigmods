package io.github.ada.stepinputnext;

import bml.actions.ActionProvider;
import bml.actions.Actions;
import bml.actions.Menu;
import bml.actions.Submenu;

public final class GateActions implements ActionProvider {
    @Override
    public void declare(Actions actions) {
        actions.category("step_input_next", "Step Input Next");
        Submenu gate = actions.submenu("gate", "Step Input Gate").in(
            Menu.selection("arranger_clip_note_time_selection"),
            Menu.selection("launcher_clip_note_time_selection"),
            Menu.selection("arranger_note_time_selection"),
            Menu.selection("launcher_note_time_selection"),
            Menu.selection("arranger_clip_note_lane_time_selection"),
            Menu.selection("launcher_clip_note_lane_time_selection"),
            Menu.selection("arranger_note_lane_time_selection"),
            Menu.selection("launcher_note_lane_time_selection"),
            Menu.selection("arranger_clip_instrument_note"),
            Menu.selection("launcher_clip_instrument_note"),
            Menu.selection("arranger_instrument_note"),
            Menu.selection("launcher_instrument_note"));
        option(gate, 0, "staccato", "Staccato");
        option(gate, 1, "normal", "Normal");
        option(gate, 2, "slur", "Slur");
    }

    private static void option(Submenu menu, int index, String id, String label) {
        menu.action("step_input_next_gate_" + id, label)
            .category("step_input_next")
            .visibleWhen(c -> GateSettings.selected() != index)
            .onRun(c -> GateSettings.select(index));
        menu.action("step_input_next_gate_" + id + "_selected", "✓ " + label)
            .menuOnly()
            .visibleWhen(c -> GateSettings.selected() == index)
            .onRun(c -> GateSettings.select(index));
    }
}

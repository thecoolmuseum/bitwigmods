package io.github.ada.listeditor;

import bml.preferences.Page;
import bml.preferences.PreferenceProvider;
import bml.preferences.Preferences;
import bml.preferences.Section;

public final class ListEditorPreferences implements PreferenceProvider {
    @Override
    public void declare(Preferences preferences) {
        Section section = preferences.section(Page.RECORDING, "list_editor", "List Editor");
        preferences.dropdown("event_preview", "Event preview", "Always", "Stopped", "None")
            .in(section).value(PreviewPolicy::mode, PreviewPolicy::setMode);
    }
}

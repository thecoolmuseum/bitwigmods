package io.github.ada.listeditor;

import bitwig.obf.DrA;
import bml.pianoroll.Clip;
import com.bitwig.flt.document.core.master.CmH;

/** Controls only short event-navigation and pitch-edit previews. */
final class PreviewPolicy {
    private static final int ALWAYS = 0, STOPPED = 1, NONE = 2;

    private PreviewPolicy() {}

    static int mode() {
        int mode = ListEditorPanels.MOD.settings().getInt("preview.mode", STOPPED);
        return mode >= ALWAYS && mode <= NONE ? mode : STOPPED;
    }

    static void setMode(int mode) {
        if (mode >= ALWAYS && mode <= NONE) ListEditorPanels.MOD.settings().putInt("preview.mode", mode);
    }

    static boolean allowed(Clip clip) {
        int mode = mode();
        if (mode == ALWAYS) return true;
        if (mode == NONE || clip == null) return false;
        try {
            if (!(clip.bitwigClip() instanceof DrA noteClip)) return false;
            CmH project = (CmH) noteClip.unz(CmH.class);
            return project != null && project.jPe() != null && !project.jPe().QDQ();
        } catch (RuntimeException | LinkageError e) {
            ListEditorPanels.MOD.log("could not read transport state", e);
            return false;
        }
    }
}

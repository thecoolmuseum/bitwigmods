package io.github.ada.stepinputnext;

import java.util.HashSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import bitwig.obf.bjW; // the piano roll's step input: the held keys, the pending notes and the step cursor
import bitwig.obf.bjY; // a key held down in step input
import bitwig.obf.bjZ; // a note step input has started but not yet written
import bml.api.Arg;
import bml.api.At;
import bml.api.Bml;
import bml.api.Hook;
import bml.api.This;

/**
 * Piano Roll: Step Input Next.
 *
 * Bitwig's step input finishes a group of keys when the last one is released: the cursor advances one
 * step, every pending note is stretched to it and written. But (1) after "move time selection one step
 * later" with a key held, Bitwig skips that advance, and (2) a key released more than a chord time
 * (120 ms) before the last one is dropped.
 *
 * This mod decides by what was pressed, not by timing. A key released while others are still down ends
 * where the advance from the cursor at its release would end it. If the cursor has not moved since, it is
 * written with the last key; if it has, it is written then, at that length.
 */
public final class StepInputHooks {
    static final Bml.Mod MOD = Bml.mod("step-input-next");

    private enum Mode { NONE, EXTEND, BACK }

    /** What the arrows did while keys were held: step forward extends, step back erases. */
    private static Mode mode = Mode.NONE;

    /** Keys released while others were still held, with the cursor at that moment. */
    private static final Map<Integer, Double> DEFERRED = new LinkedHashMap<>();

    private record Released(bjY info, double start, double at, bjZ note) {}
    private static final Map<Integer, Double> STARTS = new LinkedHashMap<>();
    private static final Map<Integer, bjY> RELEASED_INFO = new LinkedHashMap<>();
    private static final List<Released> REPEATED = new ArrayList<>();
    private static boolean finalGatePending;
    private static double finalStepLength;

    /** Keys this mod has just written itself: Bitwig must not start them again in the same release. */
    private static final Set<Integer> WRITTEN = new HashSet<>();

    private StepInputHooks() {
    }

    /** Experiment: record Bitwig's state without changing the existing input behavior. */
    private static void observe(String event, bjW input, int key) {
        try {
            StringBuilder notes = new StringBuilder();
            for (Object item : input.unz) {
                if (item instanceof bjZ note) {
                    notes.append('[').append(note.beI()).append('@').append(note.sCA())
                        .append('+').append(note.MgQ()).append(']');
                }
            }
            MOD.log("experiment " + event + " key=" + key + " cursor=" + input.sCA()
                + " selection=" + input.iMb() + ".." + input.gNZ()
                + " held=" + input.Anf.keySet() + " released=" + input.byf.keySet()
                + " deferred=" + DEFERRED + " mode=" + mode + " pending=" + notes);
        } catch (Throwable t) {
            MOD.log("experiment observation failed", t);
        }
    }

    @Hook(target = bjW.class, method = "beI(I)V", at = At.ENTRY, id = "experiment-key-press")
    public static void observePress(@This bjW input, @Arg(0) int key) {
        observe("press", input, key);
        try {
            Double at = DEFERRED.remove(key);
            bjY info = RELEASED_INFO.remove(key);
            if (at != null && info != null && mode != Mode.BACK) {
                bjZ note = pending(input, key);
                if (note != null) input.unz.remove(note);
                REPEATED.add(new Released(info, STARTS.getOrDefault(key, at), at, note));
            }
            STARTS.put(key, input.sCA());
        } catch (Throwable t) {
            MOD.log("experiment press handling failed", t);
        }
    }

    /** The pending note of this key, or null. */
    private static bjZ pending(bjW input, int key) {
        for (Object o : input.unz) { // the pending notes
            if (o instanceof bjZ note && note.beI() == key) { // beI(): its key
                return note;
            }
        }
        return null;
    }

    /** Where one advance from this cursor position ends: the next grid line (as Bitwig's own advance). */
    private static double advanced(bjW input, double cursor) {
        return input.ZRB().VNw().unz(cursor + 0.001); // ZRB(): the editor; VNw(): its grid; unz: next line
    }

    /** Apply the selected gate only to the final step, leaving earlier held steps intact. */
    private static void applyGate(bjZ note, double stepLength) {
        double length = note.MgQ();
        if (length > 0 && stepLength > 0) {
            double fraction = GateSettings.currentPercent() / 100.0;
            note.Gef(Math.max(length - Math.min(length, stepLength) * (1.0 - fraction), 1e-9));
        }
    }

    /** Bitwig writes the final group here after advancing and calculating full note lengths. */
    @Hook(target = bjW.class, method = "Gef(Z)V", at = At.ENTRY, id = "experiment-final-gate")
    public static void beforeWriteGroup(@This bjW input, @Arg(0) boolean preview) {
        if (!preview && finalGatePending) {
            finalGatePending = false;
            for (Object item : input.unz) {
                if (item instanceof bjZ note) applyGate(note, finalStepLength);
            }
        }
    }

    private static void reset() {
        mode = Mode.NONE;
        DEFERRED.clear();
        STARTS.clear();
        RELEASED_INFO.clear();
        REPEATED.clear();
        finalGatePending = false;
    }

    /** "Move time selection one step earlier" with a key held: stepping back erases and writes nothing. */
    @Hook(target = bjW.class, method = "beI(Lbjv;LdWa;LdWc;)V", at = At.ENTRY, id = "note-step-back")
    public static void beforeStepBack(@This bjW input) {
        observe("back-before", input, -1);
        if (input.Anf()) { // a key is held
            mode = Mode.BACK;
            DEFERRED.clear();
            RELEASED_INFO.clear();
            REPEATED.clear();
        }
    }

    @Hook(target = bjW.class, method = "beI(Lbjv;LdWa;LdWc;)V", at = At.BEFORE_RETURN, allReturns = true, id = "experiment-back-after")
    public static void afterStepBack(@This bjW input) {
        observe("back-after", input, -1);
    }

    /** "Move time selection one step later" with a key held: the held keys extend. */
    @Hook(target = bjW.class, method = "Gef(Lbjv;LdWa;LdWc;)V", at = At.ENTRY, id = "note-step-forward")
    public static void beforeStepForward(@This bjW input) {
        observe("forward-before", input, -1);
        if (input.Anf()) {
            mode = Mode.EXTEND;
        }
    }

    @Hook(target = bjW.class, method = "Gef(Lbjv;LdWa;LdWc;)V", at = At.BEFORE_RETURN, allReturns = true, id = "experiment-forward-after")
    public static void afterStepForward(@This bjW input) {
        observe("forward-after", input, -1);
    }

    /** A key is released. */
    @Hook(target = bjW.class, method = "Gef(I)V", at = At.ENTRY, id = "release-after-arrow")
    public static void beforeRelease(@This bjW input, @Arg(0) int key) {
        try {
            observe("release-before", input, key);
            Map<?, ?> held = input.Anf; // keys held down, by key number
            if (!held.containsKey(key)) {
                return;
            }
            boolean last = held.size() == 1;
            if (mode == Mode.BACK) { // stepping back erased: Bitwig's own release writes nothing
                if (last) {
                    reset();
                }
                return;
            }
            double cursor = input.sCA(); // sCA(): the step cursor
            if (!last) {
                DEFERRED.put(key, cursor);
                if (held.get(key) instanceof bjY info) RELEASED_INFO.put(key, info);
                if (mode == Mode.EXTEND) {
                    input.beI(true); // collecting mode, so Bitwig does not write this key now
                }
                return;
            }
            // The last key: settle the keys released before it.
            for (Released released : REPEATED) {
                bjZ note = released.note();
                if (note == null) {
                    note = input.beI(released.info(), released.start());
                    input.unz.remove(note); // do not let Bitwig stretch this finished note
                }
                note.Gef(advanced(input, released.at()) - note.sCA());
                applyGate(note, advanced(input, released.at()) - released.at());
                input.beI(note);
            }
            for (Map.Entry<Integer, Double> released : DEFERRED.entrySet()) {
                int k = released.getKey();
                double at = released.getValue();
                bjZ note = pending(input, k);
                if (Math.abs(at - cursor) < 1e-9) { // the cursor has not moved since: it joins the advance
                    if (note == null && input.byf.get(k) instanceof bjY info) {
                        input.beI(info, cursor); // a pending note at the cursor
                    }
                } else { // the cursor moved on: this key ended where its own advance would have
                    if (note == null && input.byf.get(k) instanceof bjY info) {
                        note = input.beI(info, at);
                    }
                    if (note != null) {
                        note.Gef(advanced(input, at) - note.sCA()); // Gef(d): set its length; sCA(): its start
                        applyGate(note, advanced(input, at) - at);
                        input.beI(note); // write it now
                        WRITTEN.add(k);
                    }
                }
            }
            reset();
            input.beI(true); // collecting mode: Bitwig advances, stretches and writes
            finalStepLength = advanced(input, cursor) - cursor;
            finalGatePending = true;
        } catch (Throwable t) {
            reset();
            MOD.log("release handling failed", t);
        }
    }

    /** The release is done: the keys written above no longer need to be kept out. */
    @Hook(target = bjW.class, method = "Gef(I)V", at = At.BEFORE_RETURN, allReturns = true, id = "release-done")
    public static void afterRelease(@This bjW input) {
        observe("release-after", input, -1);
        finalGatePending = false;
        WRITTEN.clear();
    }

    /** Bitwig starts a pending note for a key that already has one, or that was just written: keep as is. */
    @Hook(target = bjW.class, method = "beI(LbjY;D)LbjZ;", at = At.REPLACE_CALL, id = "no-duplicate-pending",
          callOwner = List.class, call = "add", occurrence = 1)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static boolean addPending(List pending, Object note) {
        if (note instanceof bjZ added) {
            if (WRITTEN.contains(added.beI())) {
                return true;
            }
            for (Object o : pending) {
                if (o instanceof bjZ existing && existing.beI() == added.beI()) {
                    return true;
                }
            }
        }
        return pending.add(note);
    }
}

package io.github.ada.listeditor;

/** Clip time signature; positions use quarter-note beats and 960 ticks per quarter note. */
record TimeSignature(int numerator, int denominator) {
    static final TimeSignature DEFAULT = new TimeSignature(4, 4);
    private static final int QUARTER = 960;

    static TimeSignature of(int numerator, int denominator) {
        if (numerator < 1 || denominator < 1 || 4 * QUARTER % denominator != 0) {
            return DEFAULT;
        }
        return new TimeSignature(numerator, denominator);
    }

    long beatTicks() { return 4L * QUARTER / denominator; }
    long barTicks() { return numerator * beatTicks(); }
    double beatLength() { return (double) beatTicks() / QUARTER; }
    double barLength() { return (double) barTicks() / QUARTER; }

    String time(double beats) {
        long ticks = Math.round(beats * QUARTER);
        return String.format("%03d.%d.%03d", Math.floorDiv(ticks, barTicks()) + 1,
                Math.floorMod(ticks, barTicks()) / beatTicks() + 1, Math.floorMod(ticks, beatTicks()));
    }
}

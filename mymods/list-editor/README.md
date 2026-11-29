# Piano Roll: List Editor

Work in progress (M1): a panel with a small table that shows the keys it receives.

The selected clip's time signature determines the bar and beat in time displays, time
entries, and beat/bar navigation. When it cannot be read, the editor uses 4/4. Tick
values use 960 ticks per quarter note (480 per beat in 5/8).

In Bitwig's **Settings > Recording > List Editor**, **Event preview** controls the short
sounds made while navigating notes or editing their pitch: **Always**, **Stopped** (the
default), or **None**. Stopped suppresses those previews while the project transport is
playing. This setting does not control step-recording keyboard sound; the panel's `P` key
still switches its sound on or off. If the transport state is unavailable, Stopped suppresses
the event preview rather than sounding it unexpectedly.

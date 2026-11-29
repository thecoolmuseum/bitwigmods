# Piano Roll: List Editor

A keyboard-driven list of the notes in the selected clip. Click the panel to focus it.

The selected clip's time signature determines the bar and beat in time displays, time
entries, and beat/bar navigation. When it cannot be read, the editor uses 4/4. Tick
values use 960 ticks per quarter note (480 per beat in 5/8).

## Keys

### List editing (REC off)

| Key | Function |
| --- | --- |
| Up / Down | Previous / next note |
| Left / Right | Previous / next column |
| Home / End | First / last note |
| Page Up / Page Down | Move 10 notes up / down |
| Tab / Shift+Tab | Commit and move to the next / previous cell |
| Enter / Shift+Enter | Commit and move to the next / previous note |
| Type in a cell | Edit TIME, NOTE, STEP, GATE, or VEL |
| Backspace / Esc | Remove the last typed character / cancel the entry |
| Delete | Delete the current note, or cancel an entry |
| Insert | Insert a copy of the current note at its end |
| Alt+Up / Down | Increase / decrease the current value by 1 |
| Shift+Up / Down | Increase / decrease by 10, or by an octave for NOTE |
| W | Turn step recording on |
| P | Toggle preview sound |

TIME uses `bar.beat.tick`; entering a time moves the note. STEP is the distance to
the next row in ticks: changing it moves all subsequent notes. GATE is the note
length in ticks. VEL is 1–127. Bitwig's own shortcuts, including Undo, remain available.

### Step recording (REC on)

| Key | Function |
| --- | --- |
| W | Turn step recording off |
| Z X C V B N M , / S D G H J | Play the virtual keyboard (US key positions) |
| MIDI keyboard | Enter notes and chords |
| A / L | Shift the virtual keyboard down / up an octave |
| Up / Down | Move input position back / forward by one step |
| Shift+Up / Down | Move input position by one beat |
| Ctrl+Up / Down | Move input position by one bar |
| Alt+Up / Down | Move input position by one tick |
| Home / End | Move to the clip start / the bar after the last note |
| 1–6 | Set step to whole, half, quarter, eighth, sixteenth, or thirty-second; repeat to add |
| 7 / 8 | Add a dot / make the step a triplet |
| 9, number, Enter | Divide the current step by the number |
| 0, number, Enter | Set the step directly in ticks |
| Key right of minus (`=` on US, `^` on Japanese keyboards) | Cycle the gate multiplier |
| Backslash / Yen, number, Enter | Set velocity; Enter alone selects played velocity |
| R | Rest for one step; extend held notes when keys are held |
| T | Extend the last chord or held notes by one step |
| E | Erase the last step and return to its previous position |
| P | Toggle preview sound |

In REC, click a note row to move the input position to that note. During numeric
step or velocity entry, Backspace edits and Esc cancels. There is currently no
command to jump directly to a typed time.

In Bitwig's **Settings > Recording > List Editor**, **Event preview** controls the short
sounds made while navigating notes or editing their pitch: **Always**, **Stopped** (the
default), or **None**. Stopped suppresses those previews while the project transport is
playing. This setting does not control step-recording keyboard sound; the panel's `P` key
still switches its sound on or off. If the transport state is unavailable, Stopped suppresses
the event preview rather than sounding it unexpectedly.

# SEVEN 7PLAY - what to check on the phone

Written for the person installing the build, not for a changelog reader.

## Playlists
1. Home > Playlists tile (it took the Genres tile; Genres is still in Library).
2. New Playlist, type a name, Create. It should open the new playlist.
3. On any song, three-dot > Add to playlist, pick one. The count on the
   Playlists screen should go up.
4. On a playlist row, three-dot > Rename, then Delete. Delete asks first.

## Back
5. From any screen, back returns where you came from.
6. From a tab, back returns Home.
7. On Home, back leaves the app once.
8. Tapping the tab you are already on does nothing, with no flash.

## Playback
9. Play a song, lock the screen: it keeps playing, with controls on the lock screen.
10. Unplug headphones mid-song: it pauses.
11. Previous restarts the song after three seconds, otherwise goes back one.
12. Shuffle and repeat, all three repeat modes.
13. Close the app completely, reopen: the queue, song and position come back,
    paused. Press play to continue.

## Library and scanning
14. Settings > Scanning: Ignore short clips, and Excluded folders (a folder and
    its subfolders disappear from the library).
15. Add an audio file to the phone while the app is open: it appears without
    a manual rescan.
16. Deny the audio permission, then open Home: it should say access is blocked
    and offer Settings, not a dead Scan button.

## Sound
17. Equalizer presets and bands; effects the phone does not have are disabled
    visibly, not silently.
18. Audio Effects: bass boost, virtualizer, loudness, balance.
19. Gapless on and off (a gap between tracks when off).
20. Sleep timer: a preset, a custom time, end of current track, cancel.
21. Playback speed from the Settings Playback dialog.

## Build record, 1.0.14 to 1.0.25

Newest first. One block per build: what changed in it, what he actually tested on it,
what he reported back, and what was fixed because of that report. Where a build got no
report, it says so rather than inventing one. Every entry is reconstructed from the
commits, the release tags and his own messages, so if something here disagrees with a
build, the build is right and this file is wrong.

From 1.0.26 on, a build cannot publish without its entry: the CI job reads the version
name out of `app/build.gradle.kts` and fails the publish step when this file has no
`## 1.0.N` heading for it.

### 1.0.25 (versionCode 26) - 28 December
Changed: the eagle plays behind Now Playing, looped, dimmed by a wash and a scrim,
paused with the music and with the screen off, with no audio output of its own. With a
background on, the cover becomes a card so the clip is visible around it; with the
background off the screen is byte-identical to 1.0.24. The leopard is the opening on a
cold start only, with its own audio stripped and replaced by a synthesised tone, silent
on silent and vibrate, tap to skip. Settings > Appearance gains a Live background row:
Off, Eagle, Pick from my phone. media3-ui is gone, replaced by our own cropped video
surface, which took about 460 KB back out of the APK. The build now refuses a corrupt
source file and fails on a click handler that is literally empty.
He tested: nothing yet. Published 28 December.
He reported: not yet.
Fixed because of it: the cover-art collision, which he caught before installing. A
full-bleed cover hid the background completely on every track with art, which is most
of his library. His clip is unchanged and uncut.

### 1.0.24 (versionCode 25) - 27 December
Changed: Settings is a fourth row on More, under Library, in the same card and style as
the other three. The Home top-bar button stays as well.
He tested: installed 1.0.23 and went looking for Settings.
He reported: "And how to enter settings????"
Fixed because of it: the whole reason for this build. Taking Settings off More left it
with one door he does not use. Every screen was then walked for reachability and the
list sent back, and the build now fails if a screen is registered in the graph with
nothing pointing at it.

### 1.0.23 (versionCode 24) - 27 December
Changed: the audio effects attach to the audio session the sound actually goes through,
instead of to session 0 at service start, which is why they had never done anything;
stored equaliser settings are pushed back after every attach, so they survive a restart.
More becomes a hub (Queue, Folders, Library) and everything that configures the app
moves under Settings, with the equaliser and effects together on one Audio screen.
He tested: the equaliser and the effects screens.
He reported: "they aren't crash but have no effect at all", plus the duplicate rows
between More and Settings, and "do it functionally, what needs to be in more screen
stays, and what is fit to be in settings stays".
Fixed because of it: both, and it caused the next build: the split left Settings
reachable only from the Home bar.

### 1.0.22 (versionCode 23) - 27 December
Changed: the shipping build is minified and resource-shrunk. 27.68 MB to 8.17 MB: dex
25.64 to 6.84 MB, 16 dex files to 2, resources.arsc 1.03 to 0.38 MB. R8 got the memory
it needed and narrow keep rules so crash reports stay readable.
He tested: the size of 1.0.21.
He reported: "why is the package size is too big... it must be lighter than this 27 mb",
and Poweramp as the benchmark.
Fixed because of it: yes, that build.

### 1.0.21 (versionCode 22) - 27 December
Changed: raw PCM files decode instead of failing, and one file the phone refuses no
longer takes the whole waveform down with it. The playback sheet takes its colours from
the theme instead of drawing white on white.
He tested: the waveform seek bar on a range of his tracks.
He reported: "the new wavy seek bar isn't working with all tracks and most of tracks
when played the old seek bar is present", and "white color on white layout in the
playback speed and crossfade layout".
Fixed because of it: yes, both.

### 1.0.20 (versionCode 21) - 27 December
Changed: the seek bar becomes the track's own waveform from the decoder, crossfade
lands, and the visualiser follows the beat.
He tested: this is the build the waveform report above came from.
He reported: the missing waveform on most tracks.
Fixed because of it: in 1.0.21.

### 1.0.19 (versionCode 20) - 26 December
Changed: a folder picker in Settings so the app scans only the folder he picks, and
multi-select in the Library (add to playlist, add to queue, delete).
He tested: it, then the two folder controls next to each other.
He reported: "why the 2 options, i think they are doing the same thing (folders to scan
and excluded folders) right?"
Fixed because of it: the two became one folder control, and Excluded folders kept its
own tile so nothing was lost.

### 1.0.18 (versionCode 19) - 26 December
Changed: the moon button's sheet on the playing screen gets the same timer controls as
the Sleep Timer screen.
He tested: the sleep timer.
He reported: "sleep timer is working (but you forgot to add the manual entry option to
now playing screen its not there on from settings)".
Fixed because of it: yes, that build.

### 1.0.17 (versionCode 18) - 26 December
Changed: the timer's Start button says what it will start, and the Genres glyph gets a
frame of its own.
He tested: no report recorded on this build.
Fixed because of it: nothing recorded.

### 1.0.16 (versionCode 17) - 26 December
Changed: Playlists back on Quick Access, a sleep timer he can set in seconds, the last
hardcoded English moved into resources, and the effects moved behind the connection.
He tested: the visualiser styles and the Playlists tile.
He reported: "why do you make changes on your own, we did moved Playlist option to
replace geners options on main screen, why did you revert back this change", and that
the visualiser worked in all three styles.
Fixed because of it: Playlists restored to Quick Access, with Genres kept in Library.

### 1.0.15 (versionCode 16) - 26 December
Changed: a Visualiser row and a lyric-line switch in Appearance, the sleep timer on the
playing screen, a full-screen visualiser on tap, and sheets drawn inside the screen
rather than in a dialog window.
He tested: 1.0.14.
He reported: "where to configure the visualizer android dynamic lyrics function", and
asked for two more features on the playing screen.
Fixed because of it: the settings existed but had no door, which is what this build
added.

### 1.0.14 (versionCode 15) - 26 December
Changed: the visualiser driven by live band levels taken from the playback pipeline, no
microphone permission; three styles with a sheet; the lyric line above the wave; the
note mark back to the strength he approved; dynamic colour from the wallpaper; Quick
Access glyphs rebuilt from his crop.
He tested: it.
He reported: nothing on the visuals themselves, but asked where the visualiser and the
lyric line are configured.
Fixed because of it: in 1.0.15.

## This build (1.0.7)
22. Playlists: playing a song from inside a playlist no longer crashes when the
    same song appears twice. Delete one copy and the other stays.
23. A large system font (Settings > Display > Font size, largest) keeps Home
    readable: the greeting wraps, the section titles show in full, and the four
    Quick Access labels keep a gap between them instead of running together.
    At that size three of those labels shorten with an ellipsis, which is the
    one thing the large font costs.
24. Arabic or any right-to-left language: the layout mirrors and the arrows
    point the way you navigate.
25. A small phone (320dp wide) lays out without clipping.

## This build (1.0.8)
22. Open a playlist with songs in it. It stays put: no flashing, the songs are
    there and you can tap one. It used to rebuild its list on every redraw.
23. No screen title sits under the status bar any more.
24. "Add to favorites" works everywhere: playlists, search, folders, albums,
    artists, genres and Favorites itself, not only the Library.
25. In a playlist, hold the handle on the right of a row and drag: the order
    changes and is remembered.
26. The Settings footer shows the real build version.
- Entering a playlist no longer flashes: the screen asked for the playlist's rows
  on every redraw and got a fresh, empty list each time. It now asks once.
- No screen draws its title under the status bar any more.
- "Add to favorites" works from every list, not only the Library: playlists,
  search, folders, albums, artists, genres and the Favorites screen itself.
- A playlist can be reordered by dragging a row with the handle on its right,
  which the spec asked for and the app did not have.

## This build (1.0.9)
27. Open More: every row now has its own coloured icon, and no two rows share a
    colour. Home's four Quick Access tiles are the loudest place in the app.
28. Look at the same icon twice: the tab bar's Home icon and a Quick Access tile
    are the same shape, the same colours and the same highlight, only bigger.
29. The tab you are on still reads as the tab you are on: its icon is fully lit,
    sits on a lit pill and its name takes the icon's colour. The other three
    tabs keep their colour, dimmed.
- The icons are now a colourised set. Each icon is its own illustration with its
  own two-colour gradient and its own shape, and one shared overlay holds the set
  together: the same rounded tile, the same corner radius, the same wash of light
  across the top, the same hairline edge and the same white glyph, at every size.
- Settings and More stay the two quietest tiles on purpose, so a list of nine
  coloured rows still has somewhere to rest.
- One component draws every icon, so a row icon, a Quick Access tile and a tab
  icon cannot drift apart from each other.

## This build (1.0.12)
39. Play a song whose title is Latin with Arabic in it (or Arabic with Latin in
    it), then look at Recently Played and the mini player. The title now stops
    before the time and before the play button instead of running into them.
40. The times on the right of every list now line up in their own column.

- A title ending in Arabic lays out flush at the edge of its space, with no
  trailing space, so it touched the duration on the right. The duration now holds
  its own column, with a gap no title can cross. Same fix for the mini player's
  play button. It applies to every list: Recently Played, Library, Search,
  albums, artists, folders and playlists.
- No type size changed in this build.

## This build (1.0.13)
41. Home: the greeting sits straight on the sky with its wave emoji and the
    subtitle under it, with no card around it. The four Quick Access tiles are
    pale frosted tiles with coloured icons, and every song sits in its own soft
    rounded row.
42. Home rows read artist first, song second, the way the design set draws that
    screen; every other list keeps the song as the bold line. A file with no
    artist tag keeps its song name on the bold line rather than showing
    "Unknown artist" all the way down.
43. Now Playing: the wave is the lit landscape from the design set, a floor of
    fine lines rising into humps with a bright core, rays and faint stars, and
    it fills the space under the buttons. It moves with playback and holds
    still when you pause.
44. The same landscape is on Splash, dissolving into the navy at the bottom.
45. Every slider is thick with a glowing fill and a large white thumb: the seek
    bar, the equalizer bands and the preamp.
46. Empty artwork shows a low-contrast note mark at every size, so a tile with
    no cover reads as "no picture" instead of a broken image.

- These four Home decisions came from the written design file, not from a
  reading of it: no card around the greeting, frosted Quick Access tiles, rows
  in their own containers, and artist first on that screen.
- The Equalizer keeps five bands. The design set draws six with 14k twice, which
  is a slip in the drawing, and the labels come from the device anyway.
- The 3D Surround card on Audio Effects keeps a gradient until there is an image
  for it: the design file calls it an image card but does not say what the image
  is.
- Equalizer, Audio Effects and Sleep Timer keep the simpler glowing wave, not the
  landscape: in a short band under a slider panel the landscape would read as a
  smudge, and the Equalizer's wave is blue to orange by the design file.

## This build (1.0.11)
35. Search and More now have the bottom bar, like Home and Library. They were the
    only two tabs you could not leave by tapping a tab.
36. Set the system font to its largest and open Home on a small phone: the four
    Quick Access labels read Artists, Albums, Playlists, Folders, whole, with a
    gap between them. They used to read "Arti..." and "Alb...", then later ran
    into each other.
37. Same phone, same large font: the tab labels, the song artist lines, the
    section titles and the hints under Settings rows all stay whole words. The
    artist lines and hints step their size down or wrap instead of ending in "...".
38. The app asks for no network permission at all. Check with any app inspector:
    there is no INTERNET and no ACCESS_NETWORK_STATE.

## This build (1.0.10)
30. Open Search. The title, the search box and the results used to be drawn on
    top of each other, on every build until now. They are stacked properly.
31. Turn the phone sideways on any screen. The permission dialog must not come
    back: it used to be asked again on every rotation.
32. Deny the audio permission twice (so Android stops asking), then open the app:
    it should offer Open settings, not a button that does nothing.
33. Empty the library (or a fresh install with no music): Library now offers
    Scan now, the same way Home does. It used to be a dead end.
34. Set the system font to its largest and open Home on a small phone: the moon
    must not touch "Good Night", and nothing should overlap.
- Search was three pieces of content placed in the same box, so the heading, the
  field and the list all drew at the top-left over each other.
- The greeting's emoji is now its own piece of text, so it cannot overlap the
  words at any width or font size.
- The permission dialog is no longer re-asked when the phone rotates, and after a
  permanent denial the app stops asking and points at Settings.
- Empty states use the app's own colourised icon, and the icons no longer repeat
  their name to a screen reader.

## Not yet done, so do not look for it
- Casting (out of this phase by the spec).
- Any screen that is not in the design set.

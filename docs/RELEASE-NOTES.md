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

## Not yet done, so do not look for it
- Casting (out of this phase by the spec).
- Any screen that is not in the design set.

# Rules for the build that ships.
#
# This file used to hold one line that kept every Media3 class and everything in it, which
# defeated shrinking across the whole playback stack. Media3 ships its own consumer rules for
# what it actually needs, so the blanket rule is gone.

# Crash reports have to stay readable: without these, a stack trace names anonymous classes.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# The session layer passes player state through Bundle and reflection, so these two types are
# named at runtime by the platform as well as by the app.
-keep class androidx.media3.session.MediaSession { *; }
-keep class androidx.media3.session.MediaSessionService { *; }

# Room resolves its generated database implementation by name.
-keep class * extends androidx.room.RoomDatabase { *; }

# Hilt's generated components are looked up by the annotation processor's naming scheme.
-keep class dagger.hilt.** { *; }

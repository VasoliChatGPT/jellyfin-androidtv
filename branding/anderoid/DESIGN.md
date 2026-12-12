# Anderoid Cinema

Based on Jellyfin Android TV v0.20.2. Independent application ID: `org.anderoid.cinema`; upstream Kotlin namespace retained. Native burgundy/black palette; original Jellyfin playback, authentication and server API retained. No server credentials embedded.

Launcher icon and widescreen banner derived from the original Anderoid artwork (reduced-resolution initial assets). Both XML and Compose color systems are themed; Compose section headers use a serif font.

Next: full-resolution branding assets and in-app splash; cinematic hero, D-pad sidebar, horror collections driven by real Jellyfin metadata, ivory display typography, focus effects and S23/Kunai HDMI testing. Reference artwork is a target, not a screenshot of implemented UI.

Build: Anderoid APK workflow, `:app:assembleDebug`. A persistent signing key secret is optional but required for reliable upgrades between runner builds. Preserve upstream license and credits.

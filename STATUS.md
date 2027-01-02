# Lumi status

<!-- resume-card -->
**Resume card** · updated 2026-11-12
- **State:** COMPLETE (bugs only)
- **Version:** 0.1.3
- **Last done (Dec 2):** 0.1.3 released: Request a movie tile opens Jellyseerr on Athena (http://100.73.189.28:5055) over Tailscale; Camera moved into Tools (Jordan OK'd). Needs Tailscale installed and on, on her tablet.
- **Last done:** Nov 11: 0.1.2, the new Coder's Desk app sits first in the School folder (old web link hides once the app is installed).
- **Jordan's go given Jan 2, 2027 (3:30 PM), held for one step:** 0.1.4 on branch `books-tile`: Books folder (Audiobookshelf, Comics = Kavita, Kindle) in the Kindle tile's spot. He wants Comics on the Tailscale address: https://godtiernas.tail24e538.ts.net:8443, which needs `tailscale serve` on the NAS (paste given) and must answer before merging to main. CatalogTest 12/12 and the build pass; ScreenshotTest not run (Maven Central 429 for robolectric nativeruntime), so the folder hasn't been looked at. Don't start build.yml on the branch: it would publish a Release.
- **Next step:** Bugs only.
- **Blocked on:** My files tile waits on AiData being installed on her tablet.
- **Done when:** Done: marked complete Oct 31.
<!-- /resume-card -->


## Live (v0.1.1)
- One continuous slide of tiles: sideways in landscape, down in portrait. Same tiles, they reflow.
- Call for help only calls on press and hold (a tap shows a reminder).
- Arrange mode: press and hold any tile, tap one, then tap where it goes. Same-size tiles swap, so no gaps. Reset in settings.
- Clock tile with date and today's weather (free Open-Meteo, city-level location only).
- Keep listening tile: the book she's in the middle of, with cover and progress, from Audiobookshelf on the NAS.
- Photos tile: slowly flips through her latest pictures.
- Storage tile: tablet and SD card space. Turns amber at 80% full, red at 90%.
- Call for help tile: press and hold opens a WhatsApp chat with the number set in settings.
- Folders that slide open: School, Talk, Mail, Crochet, Watch, Shopping, Home, Money, Tools.
  Folder tiles flip now and then to show the apps inside.
- My apps: anything installed later that no tile covers lands here on its own.
- All apps: every app A to Z in big rows, with an A to Z strip to jump around.
- Tiles press in when tapped (Windows Phone tilt) and swing in when the start screen opens.
- Animations stop when the tablet's "remove animations" setting is on.
- Black or white background (settings).
- Hidden settings: press and hold the clock tile.

## Tested on her tablet
- Keep listening tile against her Audiobookshelf server (http://192.168.1.82:33378/audiobookshelf), Oct 28.

## Not tested yet on her tablet
- My files tile: AiData isn't installed on her tablet yet, so it opens the Play Store page until it is.

## Next
- Unread counts on Talk and Mail (needs her to allow notification access once).

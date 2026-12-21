# TEST PATCHES

Staging repository for new Morphe patches by [gitmyasm](https://github.com/gitmyasm).
Test each patch here manually first. Once confirmed, ask ReverseKit to promote the patch
into [SM-PATCHES](https://github.com/gitmyasm/SM-PATCHES).

## Add this source to Morphe Manager

`https://github.com/gitmyasm/TEST-PATCHES`

[![Add to Morphe](.github/assets/add-to-morphe.svg)](https://morphe.software/add-source?github=gitmyasm/TEST-PATCHES&name=Test%20Patches)

## Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.0.0-dev.121](https://github.com/gitmyasm/TEST-PATCHES/releases/tag/v1.0.0-dev.121)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**87 patches** across **13 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**APTI PLUS**](PATCHES.md#apti-plus-coapril2019apti) | 8 | `1.18.0.9` | [`co.april2019.apti`](https://play.google.com/store/apps/details?id=co.april2019.apti) |
| 2 | [**Bangla Dictionary**](PATCHES.md#bangla-dictionary-comhdictionarybn) | 4 | `11.6.2` | [`com.hdictionary.bn`](https://play.google.com/store/apps/details?id=com.hdictionary.bn) |
| 3 | [**Bangla Keyboard**](PATCHES.md#bangla-keyboard-combanglakeyboardforandroid) | 3 | `17.7.6` | [`com.bangla.keyboard.for.android`](https://play.google.com/store/apps/details?id=com.bangla.keyboard.for.android) |
| 4 | [**ClipBox**](PATCHES.md#clipbox-orgclipboxplayer) | 5 | `1.6.3.2` | [`org.clipbox.player`](https://play.google.com/store/apps/details?id=org.clipbox.player) |
| 5 | [**Cool Mind**](PATCHES.md#cool-mind-mindmapmindcool) | 3 | `4.0.0` | [`mindmap.mind.cool`](https://play.google.com/store/apps/details?id=mindmap.mind.cool) |
| 6 | [**Instant Mail**](PATCHES.md#instant-mail-comtemporaryemailpro) | 4 | `8.0.0` | [`com.temporary.email.pro`](https://play.google.com/store/apps/details?id=com.temporary.email.pro) |
| 7 | [**Noji**](PATCHES.md#noji-comvedasappsflashcards) | 3 | `26.44.2` | [`com.vedasapps.flashcards`](https://play.google.com/store/apps/details?id=com.vedasapps.flashcards) |
| 8 | [**Paytm**](PATCHES.md#paytm-netone97paytm) | 9 | `10.86.13` | [`net.one97.paytm`](https://play.google.com/store/apps/details?id=net.one97.paytm) |
| 9 | [**Samsung Notes**](PATCHES.md#samsung-notes-comsamsungandroidappnotes) | 16 | `4.4.48.15` | [`com.samsung.android.app.notes`](https://play.google.com/store/apps/details?id=com.samsung.android.app.notes) |
| 10 | [**StudyDaily**](PATCHES.md#studydaily-appstudydaily) | 4 | `1.2.13` | [`app.studydaily`](https://play.google.com/store/apps/details?id=app.studydaily) |
| 11 | [**Temp Mail**](PATCHES.md#temp-mail-comtempmail) | 7 | `4.12` | [`com.tempmail`](https://play.google.com/store/apps/details?id=com.tempmail) |
| 12 | [**WPS Office**](PATCHES.md#wps-office-cnwpsmoffice_eng) | 19 | `26.11.1`, `26.11.2` | [`cn.wps.moffice_eng`](https://play.google.com/store/apps/details?id=cn.wps.moffice_eng) |
| 13 | [**Xmind**](PATCHES.md#xmind-netxminddoughnut) | 2 | `27.01.05470` | [`net.xmind.doughnut`](https://play.google.com/store/apps/details?id=net.xmind.doughnut) |
<!-- PATCHES_END -->

## Cloud reversing (no local tools needed)

Paste an APK URL into the **Analyze APK** action and let GitHub do the decompiling,
analysis and patch generation. See [AUTOMATION.md](AUTOMATION.md) for the full guide.

## Workflow

1. Generate a new patch with the **Analyze APK** action and push it to `dev` here (`feat:` commit).
2. Download the pre-release `.mpp` from Releases and test it on the target app.
3. When it works, tell ReverseKit: "move <patch> to SM Patches".
4. ReverseKit copies the patch sources into `SM-PATCHES` on `dev`, then merges to `main`
   for a stable release. The tested patch stays here too unless you ask to remove it.

## Development

```bash
./gradlew buildAndroid
# patches/build/libs/patches-*.mpp
```

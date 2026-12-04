# Launch Control XL 3 (Custom) — Bitwig controller extension

A modified copy of Bitwig's stock Launch Control XL 3 extension (from `bitwig-extensions`,
package `controllers/novation/launchcontrolxlmk3`), renamed to the `lcxl3custom` package with its
own UUID so it can sit alongside the stock script.

## DAW Control mode layout

```
            cols 1-4                         cols 5-8
row 1   selected page, remotes 1-4  |  following page, remotes 1-4
row 2   selected page, remotes 5-8  |  following page, remotes 5-8
          (red LEDs)                     (yellow LEDs)
row 3   sends 1-4 of selected track |  FX track 1 remotes 1-2 | FX track 2 remotes 1-2
          (LED = FX track colour)        (LED = FX track colour)
```

* LED brightness follows each control's value; an assigned control at 0 stays faintly lit.
* "Remotes" on row 3 are the FX tracks' **track remote controls**, from the selected track-remotes page.
* Page ▲/▼ steps the remote page; Shift + Page ▲/▼ selects the previous/next device. Track ◀/▶ selects tracks.
* The stock transport functions on row 3 (position, zoom, loop, marker, tempo) aren't available in this mode.
* DAW Mixer mode is unchanged.

The changes are in `layer/Remotes.java` (grid mapping), `layer/SendRow.java` (row 3),
`layer/XlDawControlLayer.java`, `bindings/ColorValueLightBinding.java` and `display/GradientColor.java`.

## Build & install

```
mvn package
cp target/LaunchControlXL3Custom.bwextension ~/Documents/Bitwig\ Studio/Extensions/
```

In Bitwig: Settings → Controllers → add **Novation → Launch Control XL 3 (Custom)**, and remove the
stock "Launch Control XL 3" controller if it was auto-detected, as both use the same MIDI ports.

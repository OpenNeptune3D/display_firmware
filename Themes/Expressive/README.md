# Expressive

All functions of the stock Elegoo UI in a new layout: OpenNeptune blue, Material 3 Expressive shapes and Roboto type.

![Preview](preview.png)

- One thing leads on every page: the nozzle temperature at home, the progress while printing, the value being adjusted.
- A heater keeps its color everywhere: the nozzle is blue, the bed teal.
- Sharp corners mean danger: stop, emergency stop, heater off and motors off. Everything else is round.
- Dialogs are sheets at the bottom with large stacked buttons.

Every component and id of the stock UI 1.2.16 is unchanged, so display_connector drives this theme as the stock
display (`display_type` is `elegoo` in Config.json, and the installer sets it up). The installer also turns off the model name that
display_connector writes over the home page, because the theme has its own.

What behaves differently from stock:

- The nozzle temperature on the home page turns amber from 100 °C.
- The printing page no longer shows the X and Y position and the velocity, nor labels below the light, settings and stop
  buttons.
- The print progress bar is a wave.
- Texts wrap between words instead of in the middle of a word.
- Translations that did not fit were shortened, and some wrong ones were corrected.

## Compile the TFT

`HMI/Expressive_Neptune_4.HMI` is a project file. Only the TJC editor can turn it into the file that is flashed:

1. Open the HMI in USART HMI. It converts the pictures, so the first start takes a while.
2. Compile it and look for errors, then try some pages in the simulator (Debug).
3. Save the project. This also makes the HMI much smaller.
4. Export the TFT as `tft/OpenNeptuneUi.tft` in this folder. The installer lists the theme once that file exists.

Type: Roboto. Some icons are from Google's Material Icons. Both are licensed under the
[Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Created by: Ginobeano

Different Ui Themes that can add more features, change the layout, etc.

Installing a theme flashes its TFT file to the screen and sets `display_type` in display_connector.cfg. Themes do not install any scripts. The Config.json file only describes the theme.

If a theme draws the model name on the home page itself, add `"model_name": "theme"` to its Config.json. The installer then stops display_connector from writing its own name and line over it. Installing the stock firmware or another theme switches them back on.

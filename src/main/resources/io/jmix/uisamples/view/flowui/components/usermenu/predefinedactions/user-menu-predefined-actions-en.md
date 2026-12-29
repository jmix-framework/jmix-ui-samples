The framework provides predefined actions for `userMenu`. An action is added to the menu with the `actionItem` element.

`userMenu_themeSwitch` adds a submenu for switching the color scheme of the application: system, light, or dark. The selected scheme is marked in the submenu.

The choice applies to the whole application and is saved in the local storage of the browser. The system scheme follows the settings of the operating system or the browser.

The action requires the following import in the main application class:

```java
@JsModule("./src/theme/color-scheme-switching-support.js")
```

Another predefined action, `sec_userMenuSubstituteUser`, lets the user substitute other users.

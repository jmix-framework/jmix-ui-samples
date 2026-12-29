`loginForm` has three optional controls:

- `rememberMeVisible` shows the *Remember me* checkbox.
- `localesVisible` shows the language selector.
- `forgotPasswordButtonVisible` shows the *Forgot password* button.

The list of languages is set with `setLocaleItems()`, and their names with the `localeItemLabelGenerator` handler. The state of the controls is returned by `isRememberMe()` and `getSelectedLocale()`. A click on *Forgot password* fires `ForgotPasswordEvent`.

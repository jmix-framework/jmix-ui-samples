The `loginForm` component collects a user name and a password.

When the user submits the form, `LoginEvent` with the entered values is fired. The form is disabled at that moment. Call `setEnabled(true)` to let the user submit it again.

The *Remember me* checkbox and the *Forgot password* button are visible by default. The `rememberMeVisible` and `forgotPasswordButtonVisible` attributes hide them.

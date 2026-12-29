У `loginForm` есть три необязательных элемента управления:

- `rememberMeVisible` показывает флажок *Remember me*.
- `localesVisible` показывает выбор языка.
- `forgotPasswordButtonVisible` показывает кнопку *Forgot password*.

Список языков задаёт метод `setLocaleItems()`, а их названия – обработчик `localeItemLabelGenerator`. Состояние элементов возвращают методы `isRememberMe()` и `getSelectedLocale()`. Нажатие на *Forgot password* вызывает событие `ForgotPasswordEvent`.

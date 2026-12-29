`userMenu` supports four types of items:

- `actionItem` performs an action. The item takes its text and icon from the action.
- `viewItem` opens a view specified by `viewId` or `viewClass`. With `openMode="DIALOG"`, the view opens in a dialog window.
- `textItem` shows a text and an icon.
- `componentItem` shows any component or layout.

The `separator` element divides items into groups.

Clicks on `actionItem` are handled with `ActionPerformedEvent` of its action, and clicks on `textItem` and `componentItem` with `ClickEvent` of the item.

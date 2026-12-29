The content of the `userMenu` button and the header at the top of the menu are defined by renderers. A renderer receives `UserDetails` of the current user and returns a component.

In this example, `buttonRenderer` shows the avatar, the user name, the status, and an arrow icon, and `headerRenderer` shows the avatar, the user name, and a caption. Both renderers are defined with `@Install` in the view controller.

The menu has no header by default. The `separator` element placed first in the menu separates the header from the items.

The avatar is focusable by default. The `tabindex="-1"` attribute removes it from the tab order, so that only the menu button receives focus.

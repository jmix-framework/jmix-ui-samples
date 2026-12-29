The `textItem` and `componentItem` elements can contain nested `items`, which form a submenu. Submenus can be nested in each other.

To handle a click on a nested item, specify the full path to it in `@Subscribe`, for example `userMenu.helpItem.contactItem.emailItem`.

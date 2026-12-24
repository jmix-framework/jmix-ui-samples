A `tabSheet` can show components before and after its tabs. Add them with the nested `prefix` and `suffix` elements. Each element holds one component; to add several, wrap them in a layout such as `hbox`.

In this sample, the prefix holds a tab actions menu: **Close other tabs** keeps the Home tab and the selected tab, and **Close all tabs** keeps only the Home tab. The suffix holds a button that adds a new tab.

You can also set these components in Java with the `setPrefixComponent()` and `setSuffixComponent()` methods.

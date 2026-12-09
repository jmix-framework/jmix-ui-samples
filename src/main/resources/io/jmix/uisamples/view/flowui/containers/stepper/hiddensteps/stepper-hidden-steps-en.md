A hidden step leaves the header: the other steps are numbered again, and Back and Next skip it. Hide a step with the `visible` attribute or `setVisible()`, or bind its visibility to a signal with `bindVisible()`.

Here, the **Payment** step appears when **Pay online** is checked: the checkbox writes a signal through `bindValue()`, and the step follows it.

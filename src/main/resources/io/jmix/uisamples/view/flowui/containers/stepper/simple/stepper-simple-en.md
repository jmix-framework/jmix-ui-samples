`stepper` splits a form into steps and shows one step at a time. The header shows every step and its state: completed, current, visited or not reached yet.

Buttons drive the stepper through the `stepper_back`, `stepper_next` and `stepper_finish` actions declared in the stepper's `actions` element: Back is disabled on the first step, Next hides on the last step, and Finish appears there. When the last step is completed, the stepper fires `Stepper.FinishEvent`.

A click on a completed or visited step in the header selects it. `headerNavigationEnabled="false"` turns this off: the header only shows the steps and their states, and the user moves between the steps with the buttons only. Turn it off with the checkbox above the stepper.

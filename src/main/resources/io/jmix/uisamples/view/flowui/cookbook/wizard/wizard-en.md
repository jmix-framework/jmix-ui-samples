The sample shows a wizard: a dialog that guides the user through data entry step by step. The wizard creates an `Employee` entity (see `Employee.java`) in three steps:

- basic information about the employee;
- address;
- confirmation of the entered data.

The wizard is a `stepper` in a detail view opened as a dialog. Each step is a `fragment`: the fragments declare the data containers of `WizardDialog` with `provided="true"` and bind their components to them in XML, so all steps work with the same `Employee` instance.

Before the user leaves a step forward, the stepper checks its fields, the fields inside its fragment included, and keeps the user on the step until they are valid. The **Back**, **Next** and **Finish** buttons are bound to the `stepper_back`, `stepper_next` and `stepper_finish` actions, and a click on a finished step in the header returns to it. When the last step is completed, the dialog saves the employee and closes.

Useful links:

- [Stepper]({contextPath}/sample/stepper-simple): the samples of the `stepper` component;
- [Composite Component]({contextPath}/sample/composite-component): the `AddressComponent` used on the second step;
- [Fragments]({contextPath}/sample/fragments): fragments that implement the steps.

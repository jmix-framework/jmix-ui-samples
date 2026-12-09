Before the user leaves a step forward, the stepper checks the fields of the step: required fields and validators. If a field is invalid, the stepper shows the errors, focuses the first invalid field and keeps the user on the step. Going back is not checked.

A rule of one field belongs to the field: here, a validator installed with `@Install` rejects the username `admin`, so the field shows the error as it does for the other checks.

A rule that no single field can check goes to a `Stepper.BeforeStepCompleteEvent` listener, which reports it with `addErrors()`: here, the password and its confirmation must match. The stepper shows such errors in the notification and focuses the field, as a detail view does with the errors of its `ValidationEvent`, but does not mark the field invalid.

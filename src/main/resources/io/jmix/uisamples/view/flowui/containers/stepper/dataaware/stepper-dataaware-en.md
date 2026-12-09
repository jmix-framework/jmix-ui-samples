The steps of a stepper can edit one entity: the fields of all steps are bound to the same data container. The stepper checks the fields of each step before it moves on, so the constraints of the entity apply step by step: mandatory attributes and validation annotations such as `@Email`.

When the last step is completed, the `Stepper.FinishEvent` listener saves the entity and starts over with `reset()`.

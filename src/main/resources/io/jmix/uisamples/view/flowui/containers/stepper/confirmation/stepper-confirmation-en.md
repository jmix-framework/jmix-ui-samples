A `Stepper.BeforeStepCompleteEvent` listener can keep the user on the step until an answer is known: it calls `preventStepComplete()`, and later `resume()` completes the step and goes on, while `resume(OperationResult.fail())` keeps the user on the step. Here, leaving the **Delivery** step asks to confirm the address.

A header click forward passes the steps in between one by one and fires the event for each of them, so the listener remembers the confirmed address and asks again only when it changes.

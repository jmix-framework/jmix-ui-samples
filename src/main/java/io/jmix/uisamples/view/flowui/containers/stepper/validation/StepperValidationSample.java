package io.jmix.uisamples.view.flowui.containers.stepper.validation;

import io.jmix.flowui.Notifications;
import io.jmix.flowui.component.stepper.Stepper;
import io.jmix.flowui.component.textfield.JmixPasswordField;
import io.jmix.flowui.component.validation.ValidationErrors;
import io.jmix.flowui.exception.ValidationException;
import io.jmix.flowui.kit.component.stepper.StepperStep;
import io.jmix.flowui.view.Install;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

@ViewController("stepper-validation")
@ViewDescriptor("stepper-validation.xml")
public class StepperValidationSample extends StandardView {

    @ViewComponent
    private StepperStep accountStep;
    @ViewComponent
    private JmixPasswordField passwordField;
    @ViewComponent
    private JmixPasswordField confirmPasswordField;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;

    // A rule of one field is the field's validator, so the field shows the error itself
    @Install(to = "usernameField", subject = "validator")
    private void usernameFieldValidator(String value) {
        if ("admin".equalsIgnoreCase(value)) {
            throw new ValidationException(messageBundle.getMessage("usernameTakenMessage"));
        }
    }

    @Subscribe("stepper")
    public void onStepperBeforeStepComplete(Stepper.BeforeStepCompleteEvent event) {
        // The fields of the step have passed their check: add a rule of two fields that neither field can check
        if (event.getStep() == accountStep
                && !Objects.equals(passwordField.getValue(), confirmPasswordField.getValue())) {
            ValidationErrors errors = new ValidationErrors();
            errors.add(confirmPasswordField, messageBundle.getMessage("passwordMismatchMessage"));

            event.addErrors(errors);
        }
    }

    @Subscribe("stepper")
    public void onStepperFinish(Stepper.FinishEvent event) {
        notifications.show(messageBundle.getMessage("accountCreatedNotification"));
    }
}

package io.jmix.uisamples.view.flowui.containers.stepper.confirmation;

import io.jmix.flowui.Dialogs;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.action.DialogAction;
import io.jmix.flowui.component.stepper.Stepper;
import io.jmix.flowui.component.textfield.TypedTextField;
import io.jmix.flowui.kit.component.stepper.StepperStep;
import io.jmix.flowui.util.OperationResult;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

@ViewController("stepper-confirmation")
@ViewDescriptor("stepper-confirmation.xml")
public class StepperConfirmationSample extends StandardView {

    @ViewComponent
    private StepperStep deliveryStep;
    @ViewComponent
    private TypedTextField<String> addressField;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Dialogs dialogs;
    @Autowired
    private Notifications notifications;

    private String confirmedAddress;

    @Subscribe("stepper")
    public void onStepperBeforeStepComplete(Stepper.BeforeStepCompleteEvent event) {
        String address = addressField.getValue();
        if (event.getStep() != deliveryStep || Objects.equals(address, confirmedAddress)) {
            return;
        }

        // Keep the user on the step until the dialog is answered
        event.preventStepComplete();

        dialogs.createOptionDialog()
                .withHeader(messageBundle.getMessage("confirmationDialog.header"))
                .withText(messageBundle.formatMessage("confirmationDialog.text", address))
                .withActions(
                        new DialogAction(DialogAction.Type.YES)
                                .withHandler(e -> {
                                    confirmedAddress = address;
                                    event.resume();
                                }),
                        new DialogAction(DialogAction.Type.NO)
                                .withHandler(e ->
                                        event.resume(OperationResult.fail())))
                .open();
    }

    @Subscribe("stepper")
    public void onStepperFinish(Stepper.FinishEvent event) {
        notifications.show(messageBundle.getMessage("orderPlacedNotification"));
    }
}

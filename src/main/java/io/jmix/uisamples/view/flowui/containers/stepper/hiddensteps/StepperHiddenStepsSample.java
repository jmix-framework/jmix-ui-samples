package io.jmix.uisamples.view.flowui.containers.stepper.hiddensteps;

import com.vaadin.flow.signals.local.ValueSignal;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.component.checkbox.JmixCheckbox;
import io.jmix.flowui.component.stepper.Stepper;
import io.jmix.flowui.kit.component.stepper.StepperStep;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@ViewController("stepper-hidden-steps")
@ViewDescriptor("stepper-hidden-steps.xml")
public class StepperHiddenStepsSample extends StandardView {

    @ViewComponent
    private JmixCheckbox onlinePaymentField;
    @ViewComponent
    private StepperStep paymentStep;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;

    // The Payment step is shown while the signal holds true
    private final ValueSignal<Boolean> onlinePayment = new ValueSignal<>(false);

    @Subscribe
    public void onInit(InitEvent event) {
        onlinePaymentField.bindValue(onlinePayment, onlinePayment::set);
        paymentStep.bindVisible(onlinePayment);
    }

    @Subscribe("stepper")
    public void onStepperFinish(Stepper.FinishEvent event) {
        notifications.show(messageBundle.getMessage("orderPlacedNotification"));
    }
}

package io.jmix.uisamples.view.flowui.containers.stepper.simple;

import io.jmix.flowui.Notifications;
import io.jmix.flowui.component.stepper.Stepper;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@ViewController("stepper-simple")
@ViewDescriptor("stepper-simple.xml")
public class StepperSimpleSample extends StandardView {

    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;

    @Subscribe("stepper")
    public void onStepperFinish(Stepper.FinishEvent event) {
        notifications.show(messageBundle.getMessage("accountCreatedNotification"));
    }
}

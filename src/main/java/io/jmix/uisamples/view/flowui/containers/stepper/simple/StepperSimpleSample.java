package io.jmix.uisamples.view.flowui.containers.stepper.simple;

import com.vaadin.flow.component.AbstractField.ComponentValueChangeEvent;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.component.checkbox.JmixCheckbox;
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
    private Stepper stepper;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;

    @Subscribe("headerNavigationField")
    public void onHeaderNavigationFieldValueChange(ComponentValueChangeEvent<JmixCheckbox, Boolean> event) {
        stepper.setHeaderNavigationEnabled(Boolean.TRUE.equals(event.getValue()));
    }

    @Subscribe("stepper")
    public void onStepperFinish(Stepper.FinishEvent event) {
        notifications.show(messageBundle.getMessage("accountCreatedNotification"));
    }
}

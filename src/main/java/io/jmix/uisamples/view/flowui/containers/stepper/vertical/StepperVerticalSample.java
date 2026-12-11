package io.jmix.uisamples.view.flowui.containers.stepper.vertical;

import com.vaadin.flow.component.AbstractField.ComponentValueChangeEvent;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.component.checkbox.JmixCheckbox;
import io.jmix.flowui.component.stepper.Stepper;
import io.jmix.flowui.kit.component.stepper.StepperVariant;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@ViewController("stepper-vertical")
@ViewDescriptor("stepper-vertical.xml")
public class StepperVerticalSample extends StandardView {

    @ViewComponent
    private Stepper stepper;
    @ViewComponent
    private JmixCheckbox contentBeforeStepsField;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;

    @Subscribe
    public void onInit(InitEvent event) {
        contentBeforeStepsField.setLabel(StepperVariant.CONTENT_BEFORE_STEPS.getVariantName());
    }

    @Subscribe("contentBeforeStepsField")
    public void onContentBeforeStepsFieldValueChange(ComponentValueChangeEvent<JmixCheckbox, Boolean> event) {
        if (Boolean.TRUE.equals(event.getValue())) {
            stepper.addThemeVariants(StepperVariant.CONTENT_BEFORE_STEPS);
        } else {
            stepper.removeThemeVariants(StepperVariant.CONTENT_BEFORE_STEPS);
        }
    }

    @Subscribe("stepper")
    public void onStepperFinish(Stepper.FinishEvent event) {
        notifications.show(messageBundle.getMessage("accountCreatedNotification"));
    }
}

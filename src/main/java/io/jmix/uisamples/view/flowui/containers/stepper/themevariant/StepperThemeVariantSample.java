package io.jmix.uisamples.view.flowui.containers.stepper.themevariant;

import com.vaadin.flow.component.AbstractField.ComponentValueChangeEvent;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.component.checkboxgroup.JmixCheckboxGroup;
import io.jmix.flowui.component.stepper.Stepper;
import io.jmix.flowui.kit.component.stepper.StepperVariant;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;

@ViewController("stepper-theme-variant")
@ViewDescriptor("stepper-theme-variant.xml")
public class StepperThemeVariantSample extends StandardView {

    @ViewComponent
    private Stepper stepper;
    @ViewComponent
    private JmixCheckboxGroup<StepperVariant> stepperThemesCheckboxGroup;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;

    @Subscribe
    public void onInit(InitEvent event) {
        stepperThemesCheckboxGroup.setItems(StepperVariant.values());
        stepperThemesCheckboxGroup.setItemLabelGenerator(StepperVariant::getVariantName);
    }

    @Subscribe("stepperThemesCheckboxGroup")
    public void onStepperThemesCheckboxGroupValueChange(
            ComponentValueChangeEvent<JmixCheckboxGroup<StepperVariant>, Collection<StepperVariant>> event) {
        stepper.removeThemeVariants(StepperVariant.values());

        if (event.getValue() != null) {
            stepper.addThemeVariants(event.getValue().toArray(StepperVariant[]::new));
        }
    }

    @Subscribe("stepper")
    public void onStepperFinish(Stepper.FinishEvent event) {
        notifications.show(messageBundle.getMessage("orderPlacedNotification"));
    }
}

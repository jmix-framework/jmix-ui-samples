package io.jmix.uisamples.view.flowui.cookbook.wizard;

import io.jmix.flowui.component.stepper.Stepper;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import io.jmix.uisamples.entity.Employee;

@ViewController("wizard-dialog")
@ViewDescriptor("wizard-dialog.xml")
@EditedEntityContainer("employeeDc")
@DialogMode(width = "50em", height = "35em")
public class WizardDialog extends StandardDetailView<Employee> {

    // The stepper has checked every step on the way, so the last step completes the wizard
    @Subscribe("wizard")
    public void onWizardFinish(final Stepper.FinishEvent event) {
        closeWithSave();
    }
}

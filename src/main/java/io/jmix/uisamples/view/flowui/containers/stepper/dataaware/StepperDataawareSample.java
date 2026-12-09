package io.jmix.uisamples.view.flowui.containers.stepper.dataaware;

import io.jmix.core.DataManager;
import io.jmix.core.Metadata;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.component.stepper.Stepper;
import io.jmix.flowui.model.InstanceContainer;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import io.jmix.uisamples.entity.Customer;
import org.springframework.beans.factory.annotation.Autowired;

@ViewController("stepper-dataaware")
@ViewDescriptor("stepper-dataaware.xml")
public class StepperDataawareSample extends StandardView {

    @ViewComponent
    private Stepper stepper;
    @ViewComponent
    private InstanceContainer<Customer> customerDc;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Metadata metadata;
    @Autowired
    private DataManager dataManager;
    @Autowired
    private Notifications notifications;

    @Subscribe
    public void onInit(InitEvent event) {
        customerDc.setItem(metadata.create(Customer.class));
    }

    @Subscribe("stepper")
    public void onStepperFinish(Stepper.FinishEvent event) {
        Customer customer = dataManager.save(customerDc.getItem());
        notifications.show(messageBundle.formatMessage("customerSavedNotification", customer.getInstanceName()));

        // Start over with a new customer
        customerDc.setItem(metadata.create(Customer.class));
        stepper.reset();
    }
}

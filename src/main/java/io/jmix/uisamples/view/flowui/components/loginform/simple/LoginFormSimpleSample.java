package io.jmix.uisamples.view.flowui.components.loginform.simple;

import com.vaadin.flow.component.login.AbstractLogin.LoginEvent;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.component.loginform.JmixLoginForm; // sample-hide
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@ViewController("login-form-simple")
@ViewDescriptor("login-form-simple.xml")
public class LoginFormSimpleSample extends StandardView {

    // sample-hide:start
    @ViewComponent
    private JmixLoginForm login;
    // sample-hide:end
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;
    // sample-hide:start

    @Subscribe
    public void onInit(final InitEvent event) {
        login.getElement().addPropertyChangeListener("disabled", "login", changeEvent -> {
        });
    }
    // sample-hide:end

    @Subscribe("login")
    public void onLogin(final LoginEvent event) {
        notifications.show(messageBundle.formatMessage("login.notification", event.getUsername()));

        event.getSource().setEnabled(true);
    }
}

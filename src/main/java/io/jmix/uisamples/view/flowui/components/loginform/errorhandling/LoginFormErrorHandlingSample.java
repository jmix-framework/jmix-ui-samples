package io.jmix.uisamples.view.flowui.components.loginform.errorhandling;

import com.vaadin.flow.component.login.AbstractLogin.LoginEvent;
import io.jmix.flowui.component.loginform.JmixLoginForm;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@ViewController("login-form-error-handling")
@ViewDescriptor("login-form-error-handling.xml")
public class LoginFormErrorHandlingSample extends StandardView {

    private static final String LOCKED_USERNAME = "locked";

    @ViewComponent
    private JmixLoginForm login;
    @ViewComponent
    private MessageBundle messageBundle;

    @Subscribe
    public void onInit(final InitEvent event) {
        login.setUsername(LOCKED_USERNAME);
        login.setPassword("password");
    }

    @Subscribe("login")
    public void onLogin(final LoginEvent event) {
        if (LOCKED_USERNAME.equals(event.getUsername())) {
            login.showErrorMessage(messageBundle.getMessage("accountLocked.title"),
                    messageBundle.getMessage("accountLocked.message"));
        } else {
            login.showErrorMessage(messageBundle.getMessage("badCredentials.title"),
                    messageBundle.getMessage("badCredentials.message"));
        }
    }
}

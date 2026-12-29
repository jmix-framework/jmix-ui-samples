package io.jmix.uisamples.view.flowui.components.loginform.labels;

import com.vaadin.flow.component.login.AbstractLogin.LoginEvent;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@ViewController("login-form-labels")
@ViewDescriptor("login-form-labels.xml")
public class LoginFormLabelsSample extends StandardView {

    @Subscribe("login")
    public void onLogin(final LoginEvent event) {
        event.getSource().setError(true);
    }
}

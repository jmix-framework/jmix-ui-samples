package io.jmix.uisamples.view.flowui.components.loginoverlay;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.login.AbstractLogin.LoginEvent;
import com.vaadin.flow.component.login.LoginOverlay;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.kit.action.ActionPerformedEvent;
import io.jmix.flowui.kit.component.button.JmixButton;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@ViewController("login-overlay")
@ViewDescriptor("login-overlay.xml")
public class LoginOverlaySample extends StandardView {

    @ViewComponent
    private LoginOverlay loginOverlay;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;

    @Subscribe("openButton")
    public void onOpenButtonClick(final ClickEvent<JmixButton> event) {
        loginOverlay.setOpened(true);
    }

    @Subscribe("loginOverlay")
    public void onLoginOverlayLogin(final LoginEvent event) {
        loginOverlay.close();

        notifications.show(messageBundle.formatMessage("login.notification", event.getUsername()));
    }

    @Subscribe("cancelAction")
    public void onCancelAction(final ActionPerformedEvent event) {
        loginOverlay.close();
    }
}

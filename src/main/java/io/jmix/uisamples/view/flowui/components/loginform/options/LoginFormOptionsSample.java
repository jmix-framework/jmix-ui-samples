package io.jmix.uisamples.view.flowui.components.loginform.options;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.AbstractLogin.ForgotPasswordEvent;
import com.vaadin.flow.component.login.AbstractLogin.LoginEvent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.VaadinSession;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.UiComponents;
import io.jmix.flowui.component.loginform.JmixLoginForm;
import io.jmix.flowui.kit.component.loginform.EnhancedLoginForm.LocaleChangedEvent; // sample-hide
import io.jmix.flowui.view.Install;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import io.jmix.uisamples.bean.SessionManager; // sample-hide
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Locale;

@ViewController("login-form-options")
@ViewDescriptor("login-form-options.xml")
public class LoginFormOptionsSample extends StandardView {

    private static final List<Locale> LOCALES = List.of(
            Locale.ENGLISH,
            Locale.GERMAN,
            Locale.FRENCH,
            Locale.ITALIAN,
            Locale.of("es"),
            Locale.of("ru"));

    @ViewComponent
    private JmixLoginForm login;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;
    @Autowired
    private UiComponents uiComponents;
    // sample-hide:start
    @Autowired
    private SessionManager sessionManager;
    // sample-hide:end

    @Subscribe
    public void onInit(final InitEvent event) {
        login.setLocaleItems(LOCALES);
        login.setSelectedLocale(VaadinSession.getCurrent().getLocale());
        // sample-hide:start

        login.getElement().addPropertyChangeListener("disabled", "login", changeEvent -> {
        });
        // sample-hide:end
    }

    @Install(to = "login", subject = "localeItemLabelGenerator")
    private String loginLocaleItemLabelGenerator(final Locale locale) {
        return StringUtils.capitalize(locale.getDisplayLanguage(locale));
    }

    @Subscribe("login")
    public void onLogin(final LoginEvent event) {
        notifications.show(createLoginInfo(event.getUsername()));

        event.getSource().setEnabled(true);
    }

    @Subscribe("login")
    public void onLoginForgotPassword(final ForgotPasswordEvent event) {
        notifications.show(messageBundle.getMessage("forgotPassword.notification"));
    }

    private Component createLoginInfo(String username) {
        String rememberMe = messageBundle.getMessage(login.isRememberMe() ? "yes" : "no");
        String language = loginLocaleItemLabelGenerator(login.getSelectedLocale());

        VerticalLayout layout = uiComponents.create(VerticalLayout.class);
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.add(
                new Span(messageBundle.formatMessage("loginInfo.username", username)),
                new Span(messageBundle.formatMessage("loginInfo.rememberMe", rememberMe)),
                new Span(messageBundle.formatMessage("loginInfo.language", language)));

        return layout;
    }
    // sample-hide:start

    @Subscribe("login")
    public void onLoginLocaleChanged(final LocaleChangedEvent event) {
        sessionManager.initLocale();
    }
    // sample-hide:end
}

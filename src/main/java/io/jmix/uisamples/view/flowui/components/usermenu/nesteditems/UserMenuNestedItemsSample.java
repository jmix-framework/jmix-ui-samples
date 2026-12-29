package io.jmix.uisamples.view.flowui.components.usermenu.nesteditems;

import io.jmix.flowui.Notifications;
import io.jmix.flowui.kit.component.usermenu.TextUserMenuItem;
import io.jmix.flowui.kit.component.usermenu.UserMenuItem.HasClickListener.ClickEvent;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@ViewController("user-menu-nested-items")
@ViewDescriptor("user-menu-nested-items.xml")
public class UserMenuNestedItemsSample extends StandardView {

    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;

    @Subscribe("userMenu.helpItem.documentationItem")
    public void onUserMenuHelpItemDocumentationItemClick(final ClickEvent<TextUserMenuItem> event) {
        notifications.show(messageBundle.getMessage("documentationItem.notification"));
    }

    @Subscribe("userMenu.helpItem.contactItem.emailItem")
    public void onUserMenuHelpItemContactItemEmailItemClick(final ClickEvent<TextUserMenuItem> event) {
        notifications.show(messageBundle.getMessage("emailItem.notification"));
    }

    @Subscribe("userMenu.helpItem.contactItem.phoneItem")
    public void onUserMenuHelpItemContactItemPhoneItemClick(final ClickEvent<TextUserMenuItem> event) {
        notifications.show(messageBundle.getMessage("phoneItem.notification"));
    }
}

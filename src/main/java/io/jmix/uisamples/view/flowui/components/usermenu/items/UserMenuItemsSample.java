package io.jmix.uisamples.view.flowui.components.usermenu.items;

import io.jmix.flowui.Notifications;
import io.jmix.flowui.kit.action.ActionPerformedEvent;
import io.jmix.flowui.kit.component.usermenu.ComponentUserMenuItem;
import io.jmix.flowui.kit.component.usermenu.TextUserMenuItem;
import io.jmix.flowui.kit.component.usermenu.UserMenuItem.HasClickListener.ClickEvent;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@ViewController("user-menu-items")
@ViewDescriptor("user-menu-items.xml")
public class UserMenuItemsSample extends StandardView {

    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private Notifications notifications;

    @Subscribe("aboutAction")
    public void onAboutAction(final ActionPerformedEvent event) {
        notifications.show(messageBundle.getMessage("aboutAction.notification"));
    }

    @Subscribe("userMenu.phoneItem")
    public void onUserMenuPhoneItemClick(final ClickEvent<TextUserMenuItem> event) {
        notifications.show(messageBundle.getMessage("phoneItem.notification"));
    }

    @Subscribe("userMenu.messagesItem")
    public void onUserMenuMessagesItemClick(final ClickEvent<ComponentUserMenuItem> event) {
        notifications.show(messageBundle.getMessage("messagesItem.notification"));
    }
}

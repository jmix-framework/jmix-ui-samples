package io.jmix.uisamples.view.flowui.components.usermenu.renderer;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import io.jmix.flowui.UiComponents;
import io.jmix.flowui.icon.Icons;
import io.jmix.flowui.kit.icon.JmixFontIcon;
import io.jmix.flowui.view.Install;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;

@ViewController("user-menu-renderer")
@ViewDescriptor("user-menu-renderer.xml")
public class UserMenuRendererSample extends StandardView {

    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private UiComponents uiComponents;
    @Autowired
    private Icons icons;

    @Install(to = "userMenu", subject = "buttonRenderer")
    private Component userMenuButtonRenderer(final UserDetails userDetails) {
        Div content = createUserInfo(userDetails, messageBundle.getMessage("button.caption"));
        content.addClassName("user-menu-renderer-button");
        content.add(icons.get(JmixFontIcon.CHEVRON_DOWN_SMALL));

        return content;
    }

    @Install(to = "userMenu", subject = "headerRenderer")
    private Component userMenuHeaderRenderer(final UserDetails userDetails) {
        return createUserInfo(userDetails, messageBundle.getMessage("header.caption"));
    }

    private Div createUserInfo(UserDetails userDetails, String captionText) {
        Avatar avatar = uiComponents.create(Avatar.class);
        avatar.setName(userDetails.getUsername());
        avatar.getElement().setAttribute("tabindex", "-1");

        Span name = uiComponents.create(Span.class);
        name.setText(userDetails.getUsername());
        name.setClassName("name");

        Span caption = uiComponents.create(Span.class);
        caption.setText(captionText);
        caption.setClassName("caption");

        Div userInfo = uiComponents.create(Div.class);
        userInfo.setClassName("user-menu-renderer-info");
        userInfo.add(avatar, name, caption);

        return userInfo;
    }
}

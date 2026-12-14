package io.jmix.uisamples.view.flowui.components.codeeditor.suffix;

import com.vaadin.flow.component.ClickEvent;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.kit.component.button.JmixButton;
import io.jmix.flowui.view.*;
import org.springframework.beans.factory.annotation.Autowired;

@ViewController("code-editor-suffix")
@ViewDescriptor("code-editor-suffix.xml")
public class CodeEditorSuffixSample extends StandardView {

    // tag::suffix[] sample-hide
    @Autowired
    private Notifications notifications;

    @Subscribe(id = "helpButton", subject = "clickListener")
    public void onHelpButtonClick(ClickEvent<JmixButton> event) {
        notifications.create("The script receives the entered value in the 'value' variable "
                        + "and returns an error message, or null if the value is valid")
                .withCloseable(true)
                .show();
    }
    // end::suffix[] sample-hide
}

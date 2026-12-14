package io.jmix.uisamples.view.flowui.components.codeeditor.suffix;

import com.vaadin.flow.component.ClickEvent;
import io.jmix.core.Resources;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.component.codeeditor.CodeEditor;
import io.jmix.flowui.kit.component.button.JmixButton;
import io.jmix.flowui.kit.component.codeeditor.CodeEditorMode;
import io.jmix.flowui.view.*;
import org.springframework.beans.factory.annotation.Autowired;

@ViewController("code-editor-suffix")
@ViewDescriptor("code-editor-suffix.xml")
public class CodeEditorSuffixSample extends StandardView {

    private static final String DEFAULT_FILE_PATH = "io/jmix/uisamples/codeeditorexample/";

    @ViewComponent
    private CodeEditor codeEditor;

    @Autowired
    private Resources resources;
    @Autowired
    private Notifications notifications;

    @Subscribe
    public void onInit(InitEvent event) {
        codeEditor.setValue(resources.getResourceAsString(DEFAULT_FILE_PATH + CodeEditorMode.GROOVY));
    }

    // tag::suffix[] sample-hide
    @Subscribe(id = "helpButton", subject = "clickListener")
    public void onHelpButtonClick(ClickEvent<JmixButton> event) {
        notifications.create("The script selects managers and employees whose salary is above the threshold")
                .withCloseable(true)
                .show();
    }
    // end::suffix[] sample-hide
}

package io.jmix.uisamples.view.flowui.components.switchcomponent.themevariant;

import com.vaadin.flow.component.AbstractField.ComponentValueChangeEvent;
import com.vaadin.flow.component.checkbox.SwitchVariant;
import io.jmix.flowui.component.checkbox.Switch;
import io.jmix.flowui.component.checkboxgroup.JmixCheckboxGroup;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
// sample-hide:start
import io.jmix.uisamples.theme.AppTheme;
import io.jmix.uisamples.theme.ThemeManager;
import org.springframework.beans.factory.annotation.Autowired;
// sample-hide:end

import java.util.Collection;

@ViewController("switch-theme-variant")
@ViewDescriptor("switch-theme-variant.xml")
public class SwitchThemeVariantSample extends StandardView {

    @ViewComponent
    private Switch notificationsSwitch;
    @ViewComponent
    private JmixCheckboxGroup<SwitchVariant> switchThemesCheckboxGroup;
    // sample-hide:start
    @Autowired
    private ThemeManager themeManager;
    // sample-hide:end

    @Subscribe
    public void onInit(InitEvent event) {
        if (themeManager.getCurrentTheme() == AppTheme.LUMO) { // sample-hide
        // theme-only:lumo
        switchThemesCheckboxGroup.setItems(SwitchVariant.ICON, SwitchVariant.AURA_REVERSE);
        // theme-only:lumo:end
        } else { // sample-hide
        // theme-only:aura
        switchThemesCheckboxGroup.setItems(SwitchVariant.values());
        // theme-only:aura:end
        } // sample-hide
        switchThemesCheckboxGroup.setItemLabelGenerator(SwitchVariant::getVariantName);
    }

    @Subscribe("switchThemesCheckboxGroup")
    public void onSwitchThemesCheckboxGroupValueChange(
            ComponentValueChangeEvent<JmixCheckboxGroup<SwitchVariant>, Collection<SwitchVariant>> event) {
        notificationsSwitch.removeThemeVariants(SwitchVariant.values());

        if (event.getValue() != null) {
            notificationsSwitch.addThemeVariants(event.getValue().toArray(SwitchVariant[]::new));
        }
    }
}

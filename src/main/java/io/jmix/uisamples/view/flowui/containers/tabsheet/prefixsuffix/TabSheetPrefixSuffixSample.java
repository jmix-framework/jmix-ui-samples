package io.jmix.uisamples.view.flowui.containers.tabsheet.prefixsuffix;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.tabs.Tab;
import io.jmix.flowui.component.tabsheet.JmixTabSheet;
import io.jmix.flowui.kit.component.button.JmixButton;
import io.jmix.flowui.kit.component.dropdownbutton.DropdownButtonItem;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@ViewController("tabsheet-prefix-suffix")
@ViewDescriptor("tabsheet-prefix-suffix.xml")
public class TabSheetPrefixSuffixSample extends StandardView {

    // tag::prefix-suffix[] sample-hide
    @ViewComponent
    protected JmixTabSheet tabSheet;

    protected int lastTabNumber = 2;

    @Subscribe("addTabButton")
    protected void onAddTabButtonClick(ClickEvent<JmixButton> event) {
        lastTabNumber++;
        String label = "Tab " + lastTabNumber;
        Tab tab = tabSheet.add(label, new Span(label + " content"));
        tabSheet.setSelectedTab(tab);
    }

    @Subscribe("tabActionsButton.closeOtherTabsItem")
    protected void onCloseOtherTabsItemClick(DropdownButtonItem.ClickEvent event) {
        closeTabs(true);
    }

    @Subscribe("tabActionsButton.closeAllTabsItem")
    protected void onCloseAllTabsItemClick(DropdownButtonItem.ClickEvent event) {
        closeTabs(false);
        tabSheet.setSelectedIndex(0);
    }

    protected void closeTabs(boolean keepSelected) {
        Tab selectedTab = tabSheet.getSelectedTab();
        // The Home tab at index 0 always stays open
        for (int i = tabSheet.getTabCount() - 1; i > 0; i--) {
            Tab tab = tabSheet.getTabAt(i);
            if (!keepSelected || tab != selectedTab) {
                tabSheet.remove(tab);
            }
        }
    }
    // end::prefix-suffix[] sample-hide
}

package io.jmix.uisamples.view.flowui.facets.urlqueryparameters.tabs;

import com.vaadin.flow.component.tabs.Tabs;
import io.jmix.flowui.model.CollectionLoader;
import io.jmix.flowui.view.*;
import io.jmix.uisamples.entity.Customer;
import io.jmix.uisamples.entity.CustomerGrade;

@ViewController("url-query-parameters-tabs")
@ViewDescriptor("url-query-parameters-tabs.xml")
public class UrlQueryParametersTabsSample extends StandardView {

    @ViewComponent
    private CollectionLoader<Customer> customersDl;

    @Subscribe("gradeTabs")
    public void onGradeTabsSelectedChange(final Tabs.SelectedChangeEvent event) {
        CustomerGrade grade = switch (event.getSelectedTab().getId().orElse("")) {
            case "premium" -> CustomerGrade.PREMIUM;
            case "high" -> CustomerGrade.HIGH;
            case "standard" -> CustomerGrade.STANDARD;
            default -> null;
        };

        customersDl.setParameter("grade", grade);
        customersDl.load();
    }
}

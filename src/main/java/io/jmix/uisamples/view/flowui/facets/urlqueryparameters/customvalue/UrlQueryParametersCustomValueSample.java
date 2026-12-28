package io.jmix.uisamples.view.flowui.facets.urlqueryparameters.customvalue;

import io.jmix.flowui.view.Install;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import io.jmix.uisamples.entity.CustomerGrade;
import org.apache.commons.lang3.EnumUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

@ViewController("url-query-parameters-custom-value")
@ViewDescriptor("url-query-parameters-custom-value.xml")
public class UrlQueryParametersCustomValueSample extends StandardView {

    @Install(to = "urlQueryParameters.gradesBinder", subject = "serializer")
    private String gradesBinderSerializer(final Collection<CustomerGrade> grades) {
        return grades.stream()
                .map(CustomerGrade::name)
                .collect(Collectors.joining(","));
    }

    @Install(to = "urlQueryParameters.gradesBinder", subject = "deserializer")
    private Collection<CustomerGrade> gradesBinderDeserializer(final String param) {
        return Arrays.stream(param.split(","))
                .map(name -> EnumUtils.getEnum(CustomerGrade.class, name))
                .filter(Objects::nonNull)
                .toList();
    }
}

package io.jmix.uisamples.component.addresscomponent;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import io.jmix.core.DataManager;
import io.jmix.core.MessageTools;
import io.jmix.core.Metadata;
import io.jmix.core.Sort;
import io.jmix.core.metamodel.model.MetaClass;
import io.jmix.flowui.UiComponents;
import io.jmix.flowui.component.ComponentContainer;
import io.jmix.flowui.component.combobox.EntityComboBox;
import io.jmix.flowui.component.formlayout.JmixFormLayout;
import io.jmix.flowui.component.textfield.TypedTextField;
import io.jmix.flowui.data.value.ContainerValueSource;
import io.jmix.flowui.model.CollectionContainer;
import io.jmix.flowui.model.DataComponents;
import io.jmix.flowui.model.InstanceContainer;
import io.jmix.uisamples.entity.Address;
import io.jmix.uisamples.entity.City;
import io.jmix.uisamples.entity.Country;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static io.jmix.flowui.component.UiComponentUtils.sameId;

public class AddressComponent extends Composite<JmixFormLayout> implements ComponentContainer {

    protected final DataManager dataManager;
    private final CollectionContainer<Country> countriesContainer;
    private final CollectionContainer<City> citiesContainer;

    private final TypedTextField<String> zipField;
    private final EntityComboBox<Country> countryEntityComboBox;
    private final EntityComboBox<City> cityEntityComboBox;
    private final TypedTextField<String> addressLine;

    @SuppressWarnings({"unchecked"})
    public AddressComponent(UiComponents uiComponents, DataComponents dataComponents, DataManager dataManager,
                            Metadata metadata, MessageTools messageTools) {
        this.dataManager = dataManager;

        // The labels are the captions of the Address attributes, so they follow the locale
        MetaClass addressMetaClass = metadata.getClass(Address.class);

        zipField = uiComponents.create(TypedTextField.class);
        zipField.setMaxLength(32);
        zipField.setLabel(messageTools.getPropertyCaption(addressMetaClass, "zip"));

        countryEntityComboBox = uiComponents.create(EntityComboBox.class);
        countryEntityComboBox.setLabel(messageTools.getPropertyCaption(addressMetaClass, "country"));

        cityEntityComboBox = uiComponents.create(EntityComboBox.class);
        cityEntityComboBox.setLabel(messageTools.getPropertyCaption(addressMetaClass, "city"));

        addressLine = uiComponents.create(TypedTextField.class);
        addressLine.setLabel(messageTools.getPropertyCaption(addressMetaClass, "addressLine"));

        countriesContainer = dataComponents.createCollectionContainer(Country.class);
        countriesContainer.addItemChangeListener(countryItemChangeEvent -> loadCities());
        countryEntityComboBox.setItems(countriesContainer);

        citiesContainer = dataComponents.createCollectionContainer(City.class);
        cityEntityComboBox.setItems(citiesContainer);
    }

    private void loadCountries() {
        List<Country> countries = dataManager.load(Country.class).all().sort(Sort.by("name")).list();
        countriesContainer.setItems(countries);
    }

    private void loadCities() {
        List<City> cities = dataManager.load(City.class)
                .query("e.country = ?1", countriesContainer.getItemOrNull())
                .list();
        citiesContainer.setItems(cities);
    }

    @Override
    protected JmixFormLayout initContent() {
        JmixFormLayout content = super.initContent();
        content.add(zipField, countryEntityComboBox, cityEntityComboBox, addressLine);
        return content;
    }

    public void setDataContainer(InstanceContainer<Address> instanceContainer) {
        zipField.setValueSource(new ContainerValueSource<>(instanceContainer, "zip"));
        addressLine.setValueSource(new ContainerValueSource<>(instanceContainer, "addressLine"));
        countryEntityComboBox.setValueSource(new ContainerValueSource<>(instanceContainer, "country"));
        cityEntityComboBox.setValueSource(new ContainerValueSource<>(instanceContainer, "city"));

        loadCountries();
        loadCities();
    }

    @Override
    public Optional<Component> findOwnComponent(String id) {
        return getChildren()
                .filter(component -> sameId(component, id))
                .findFirst();
    }

    @Override
    public Collection<Component> getOwnComponents() {
        return getChildren().sequential().collect(Collectors.toList());
    }
}

The `field` element of the `urlQueryParameters` facet cannot convert the value of a field that holds several values on its own. In this case, define the conversion in the view controller: assign an id to the `field` element and implement two handlers with the `@Install` annotation. The `serializer` handler converts the field value to a string for the URL, and the `deserializer` handler converts the string back.

In this sample, the grades selected in `multiSelectComboBox` are stored in the `grades` parameter as a comma-separated list of names. The sample is opened with two grades in the URL. Change the selection and refresh the page to make sure that it is preserved. Unknown names in the URL are skipped by the `deserializer` handler.

Use the same handlers for a field with a single value if the default format of the URL parameter does not suit you.

The `field` element of the `urlQueryParameters` facet binds the value of an input field to a URL query parameter. In this sample, it preserves the state of a custom filter: the fields above the grid provide values for the query conditions, and the `dataLoadCoordinator` facet reloads the data when these values change.

The sample is opened with the `grade` and `minAge` parameters in the URL, so the grid is already filtered. Change the fields and see that the URL changes too. If you refresh the page or open the same URL in another browser tab, the fields get the same values. When you clear a field, its parameter is removed from the URL.

The type of the value is determined from the field itself, so texts, numbers, dates, enums, and entities do not require any code. A value that does not match the type, for example `minAge=abc`, is ignored. If you omit the `param` attribute, the component id is used as the parameter name.

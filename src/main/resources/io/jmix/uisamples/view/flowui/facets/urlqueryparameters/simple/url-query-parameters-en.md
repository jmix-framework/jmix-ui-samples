The `urlQueryParameters` facet declaratively binds the view state to the URL. The state is preserved when the user navigates between views or refreshes the browser page.

A typical example is an entity list view with pagination and a filter. The user refreshes the page, or opens a detail view and returns, and the current page and the filter conditions stay the same.

The facet supports the following elements:

- `pagination`
- `propertyFilter`
- `genericFilter`
- `dataGridFilter`: filters in the column headers of a data grid
- `tabSheet` and `tabs`: the selected tab, see [UrlQueryParameters with tabs]({contextPath}/sample/url-query-parameters-tabs)
- `field`: the value of an input field, see [UrlQueryParameters with fields]({contextPath}/sample/url-query-parameters-fields) and [UrlQueryParameters with custom value]({contextPath}/sample/url-query-parameters-custom-value)

The sample is opened with a condition on the customer's age in the URL, so the filter is already applied. Go to the next page and see that the pagination parameters are added to the URL. Refresh the browser page, and both the filter and the pagination are restored.

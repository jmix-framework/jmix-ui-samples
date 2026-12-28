The `tabSheet` and `tabs` elements of the `urlQueryParameters` facet bind the selected tab to a URL query parameter, so a link or a page refresh opens the same tab. The parameter value is the tab id, therefore it makes sense to give tabs short and readable ids.

Select the Products tab or one of the customer grades and see that the `section` and `grade` parameters appear in the URL. Refresh the page, and the same tabs are selected. A hidden, disabled, or unknown tab specified in the URL is ignored.

The Products tab is lazy: its content is created when the tab is selected for the first time, no matter whether the user or the URL selects it. Components inside a lazy tab cannot be bound to the URL, because they do not exist yet when the view is opened.

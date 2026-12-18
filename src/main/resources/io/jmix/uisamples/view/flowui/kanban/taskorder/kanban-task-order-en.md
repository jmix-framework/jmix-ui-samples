The **Kanban** board keeps the place of a task card in its column when the `order` attribute of `propertiesMapping` refers to an `Integer` attribute of the entity — here `sortOrder` of `KanbanTask`. The position is part of the data, so every user of the board sees the same order.

The board shows the tasks of a column in ascending order of this attribute, and tasks without a value go last: in this sample `Organize a webinar` has no position yet and is shown at the bottom of its column. The data loader needs no `order by`.

When a card is dropped, the component writes its new position, as a rule only to the dropped task: it gets a value between its neighbours. Tasks without a value directly above it get values too, and the whole column is renumbered only when there is no room left between the neighbours.

The positions are saved like other changes made on the board: here `autoSave="true"` saves the data context of the view, so the order survives a page reload. A custom `saveDelegate` is called once with the dropped task, even when several tasks get new positions.

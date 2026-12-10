/*
 * Copyright 2026 Haulmont.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.jmix.uisamples.view.sys.main;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import io.jmix.core.Messages;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * Resizable edge of the main menu. The width is kept in the browser's {@code localStorage}.
 */
@Tag("drawer-handle")
@JsModule("./src/component/drawer-handle/drawer-handle.js")
public class DrawerHandle extends Component implements HasStyle, ApplicationContextAware {

    public DrawerHandle() {
        addClassName("main-view-drawer-handle");

        getElement()
                .setAttribute("role", "separator")
                .setAttribute("aria-orientation", "vertical")
                .setAttribute("tabindex", "0");
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Messages messages = applicationContext.getBean(Messages.class);

        getElement().setAttribute("aria-label", messages.getMessage(getClass(), "drawerHandle.ariaLabel"));
    }
}

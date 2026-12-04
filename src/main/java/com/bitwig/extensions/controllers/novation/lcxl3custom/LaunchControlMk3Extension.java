package com.bitwig.extensions.controllers.novation.lcxl3custom;

import java.util.Set;

import com.bitwig.extension.controller.ControllerExtension;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.HardwareSurface;
import com.bitwig.extensions.controllers.novation.lcxl3custom.definition.AbstractLaunchControlExtensionDefinition;
import com.bitwig.extensions.framework.di.Context;

public class LaunchControlMk3Extension extends ControllerExtension {

    private final AbstractLaunchControlExtensionDefinition definition;
    private HardwareSurface surface;
    private Context diContext;

    public LaunchControlMk3Extension(final AbstractLaunchControlExtensionDefinition definition,
        final ControllerHost host) {
        super(definition, host);
        this.definition = definition;
    }

    @Override
    public void init() {
        diContext = new Context(this, Set.of("XLModel"));
        diContext.registerService(AbstractLaunchControlExtensionDefinition.class, definition);
        surface = diContext.getService(HardwareSurface.class);
        diContext.activate();
    }

    @Override
    public void exit() {
        diContext.deactivate();
    }

    @Override
    public void flush() {
        surface.updateHardware();
    }

}

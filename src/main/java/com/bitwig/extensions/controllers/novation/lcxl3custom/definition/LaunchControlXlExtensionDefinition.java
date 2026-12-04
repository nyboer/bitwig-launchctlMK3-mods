package com.bitwig.extensions.controllers.novation.lcxl3custom.definition;

import java.util.UUID;

import com.bitwig.extension.api.PlatformType;
import com.bitwig.extension.controller.AutoDetectionMidiPortNamesList;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extensions.controllers.novation.lcxl3custom.LaunchControlMk3Extension;

public class LaunchControlXlExtensionDefinition extends AbstractLaunchControlExtensionDefinition {
    private static final UUID DRIVER_ID = UUID.fromString("8647e250-a40c-4223-a3be-467aefffccd5");

    public LaunchControlXlExtensionDefinition() {
    }

    @Override
    public boolean isXlVersion() {
        return true;
    }

    @Override
    public String getName() {
        return "Launch Control XL 3 (Custom)";
    }

    @Override
    public UUID getId() {
        return DRIVER_ID;
    }

    @Override
    public String getHardwareModel() {
        return "Launch Control XL 3";
    }

    @Override
    public String getHelpFilePath() {
        return "Controllers/Novation/Launch Control XL 3.pdf";
    }

    @Override
    public void listAutoDetectionMidiPortNames(final AutoDetectionMidiPortNamesList list,
        final PlatformType platformType) {
        if (platformType == PlatformType.WINDOWS) {
            list.add(new String[] {"MIDIIN2 (LCXL3 1 MIDI)"}, new String[] {"MIDIOUT2 (LCXL3 1 MIDI)"});
        } else if (platformType == PlatformType.MAC) {
            list.add(new String[] {"LCXL3 1 DAW Out"}, new String[] {"LCXL3 1 DAW In"});
        } else if (platformType == PlatformType.LINUX) {
            list.add(new String[] {"LCXL3 1 LCXL3 1 DAW Out"}, new String[] {"LCXL3 1 LCXL3 1 DAW In"});
        }
    }

    @Override
    public LaunchControlMk3Extension createInstance(final ControllerHost host) {
        return new LaunchControlMk3Extension(this, host);
    }
}

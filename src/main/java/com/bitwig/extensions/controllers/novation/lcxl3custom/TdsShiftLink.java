package com.bitwig.extensions.controllers.novation.lcxl3custom;

import java.io.IOException;

import com.bitwig.extension.api.opensoundcontrol.OscConnection;
import com.bitwig.extension.api.opensoundcontrol.OscModule;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.Preferences;
import com.bitwig.extension.controller.api.SettableEnumValue;
import com.bitwig.extension.controller.api.SettableRangedValue;
import com.bitwig.extensions.framework.di.Component;

/**
 * Forwards the Shift button to the TDS-8 Remotes controller script over OSC:
 * {@code /lcxl/shift 1} on press, {@code /lcxl/shift 0} on release, to 127.0.0.1.
 * Two controller scripts can't share the LCXL's MIDI port, so this is how the
 * TDS-8 script learns about Shift. Sending to a port nobody listens on is harmless.
 */
@Component
public class TdsShiftLink {

    public static final String ADDRESS = "/lcxl/shift";
    private static final int DEFAULT_PORT = 8004;

    private final ControllerHost host;
    private OscConnection connection;
    private boolean enabled = true;

    public TdsShiftLink(final ControllerHost host, final LaunchControlXlHwElements hwElements) {
        this.host = host;
        final Preferences prefs = host.getPreferences();

        final SettableEnumValue enabledSetting =
            prefs.getEnumSetting("Send Shift to TDS-8", "TDS-8 Remotes", new String[] {"On", "Off"}, "On");
        enabledSetting.addValueObserver(value -> enabled = "On".equals(value));

        final SettableRangedValue portSetting =
            prefs.getNumberSetting("OSC port", "TDS-8 Remotes", 1, 65535, 1, "", DEFAULT_PORT);
        final int port = (int) Math.round(portSetting.getRaw());
        // The connection is made once, so a new port needs a restart.
        portSetting.addRawValueObserver(value -> {
            if ((int) Math.round(value) != port) {
                host.restart();
            }
        });

        final OscModule osc = host.getOscModule();
        connection = osc.connectToUdpServer("127.0.0.1", port, osc.createAddressSpace());

        hwElements.getShiftState().addValueObserver(this::send);
    }

    private void send(final boolean pressed) {
        if (!enabled || connection == null) {
            return;
        }
        try {
            connection.sendMessage(ADDRESS, pressed ? 1 : 0);
        } catch (final IOException e) {
            host.println("TDS-8 shift link: " + e.getMessage());
        }
    }
}

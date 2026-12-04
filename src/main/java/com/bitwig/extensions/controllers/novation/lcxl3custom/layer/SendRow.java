package com.bitwig.extensions.controllers.novation.lcxl3custom.layer;

import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.CursorRemoteControlsPage;
import com.bitwig.extension.controller.api.CursorTrack;
import com.bitwig.extension.controller.api.Parameter;
import com.bitwig.extension.controller.api.Send;
import com.bitwig.extension.controller.api.SendBank;
import com.bitwig.extension.controller.api.Track;
import com.bitwig.extension.controller.api.TrackBank;
import com.bitwig.extensions.controllers.novation.lcxl3custom.LaunchControlXlHwElements;
import com.bitwig.extensions.controllers.novation.lcxl3custom.bindings.ColorValueLightBinding;
import com.bitwig.extensions.controllers.novation.lcxl3custom.bindings.DisplayId;
import com.bitwig.extensions.controllers.novation.lcxl3custom.bindings.ParameterDisplayBinding;
import com.bitwig.extensions.controllers.novation.lcxl3custom.bindings.RelativeEncoderBinding;
import com.bitwig.extensions.controllers.novation.lcxl3custom.control.LaunchRelativeEncoder;
import com.bitwig.extensions.controllers.novation.lcxl3custom.display.DisplayControl;
import com.bitwig.extensions.framework.Layer;

/**
 * Third encoder row in DAW Control mode.
 * <pre>
 *   cols 0-3: sends 1-4 of the selected track (LED = colour of FX track 1-4)
 *   cols 4-5: track remote controls 1-2 of FX (send) track 1
 *   cols 6-7: track remote controls 1-2 of FX (send) track 2
 * </pre>
 */
class SendRow {

    private static final int ROW = 2;
    private static final int SEND_COUNT = 4;
    private static final int FX_TRACK_COUNT = 2;
    private static final int REMOTES_PER_FX_TRACK = 2;

    private final CursorTrack cursorTrack;
    private final TrackBank effectTrackBank;
    private final CursorRemoteControlsPage[] fxRemotes = new CursorRemoteControlsPage[FX_TRACK_COUNT];

    SendRow(final ControllerHost host, final CursorTrack cursorTrack) {
        this.cursorTrack = cursorTrack;
        this.effectTrackBank = host.createEffectTrackBank(FX_TRACK_COUNT, 0);
        for (int i = 0; i < FX_TRACK_COUNT; i++) {
            final Track fxTrack = effectTrackBank.getItemAt(i);
            fxTrack.exists().markInterested();
            fxRemotes[i] = fxTrack.createCursorRemoteControlsPage(8);
        }
    }

    void bind(final Layer layer, final LaunchControlXlHwElements hwElements, final DisplayControl displayControl) {
        final SendBank sendBank = cursorTrack.sendBank();
        for (int i = 0; i < SEND_COUNT; i++) {
            final Send send = sendBank.getItemAt(i);
            final LaunchRelativeEncoder encoder = hwElements.getRelativeEncoder(ROW, i);
            layer.addBinding(new ParameterDisplayBinding(
                new DisplayId(encoder.getTargetId(), displayControl), cursorTrack.name(), send));
            layer.addBinding(new RelativeEncoderBinding(send, encoder));
            layer.addBinding(new ColorValueLightBinding(send, send.sendChannelColor(), encoder.getLight()));
        }

        for (int t = 0; t < FX_TRACK_COUNT; t++) {
            final Track fxTrack = effectTrackBank.getItemAt(t);
            for (int p = 0; p < REMOTES_PER_FX_TRACK; p++) {
                final int col = SEND_COUNT + t * REMOTES_PER_FX_TRACK + p;
                final Parameter parameter = fxRemotes[t].getParameter(p);
                final LaunchRelativeEncoder encoder = hwElements.getRelativeEncoder(ROW, col);
                layer.addBinding(new ParameterDisplayBinding(
                    new DisplayId(encoder.getTargetId(), displayControl), fxTrack.name(), parameter));
                layer.addBinding(new RelativeEncoderBinding(parameter, encoder));
                layer.addBinding(new ColorValueLightBinding(parameter, fxTrack.color(), encoder.getLight()));
            }
        }
    }
}

package com.bitwig.extensions.controllers.novation.lcxl3custom.layer;

import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extensions.controllers.novation.commonsmk3.RgbState;
import com.bitwig.extensions.controllers.novation.lcxl3custom.CcConstValues;
import com.bitwig.extensions.controllers.novation.lcxl3custom.LaunchControlXlHwElements;
import com.bitwig.extensions.controllers.novation.lcxl3custom.LaunchViewControl;
import com.bitwig.extensions.controllers.novation.lcxl3custom.bindings.SegmentDisplayBinding;
import com.bitwig.extensions.controllers.novation.lcxl3custom.control.LaunchButton;
import com.bitwig.extensions.controllers.novation.lcxl3custom.display.DisplayControl;
import com.bitwig.extensions.framework.Layers;
import com.bitwig.extensions.framework.di.Component;

@Component(tag = "XLModel")
public class XlDawControlLayer extends AbstractDawControlLayer {
    
    private final SendRow sendRow;
    
    public XlDawControlLayer(final Layers layers, final ControllerHost host, final LaunchControlXlHwElements hwElements,
        final LaunchViewControl viewControl, final DisplayControl displayControl,
        final TransportHandler transportHandler) {
        super(layers, hwElements, viewControl, displayControl, transportHandler, host);
        // Rows 1-2: two 4x2 grids (selected remote page | following remote page)
        deviceRemotes.bind(this, hwElements, displayControl);
        // Row 3: selected track sends 1-4 | FX track 1 remotes 1-2 | FX track 2 remotes 1-2
        sendRow = new SendRow(host, cursorTrack);
        sendRow.bind(this, hwElements, displayControl);
        
        bindNavigation(hwElements);
        transportHandler.bindTrackNavigation(this);
        transportHandler.setTrackNavigation(this::navigateTracks);
        
        selectTrackBinding =
            new SegmentDisplayBinding("Select Track", cursorTrack.name(), displayControl.getTemporaryDisplay());
        this.addBinding(selectTrackBinding);
    }
    
    
    private void bindNavigation(final LaunchControlXlHwElements hwElements) {
        final LaunchButton pageUpButton = hwElements.getButtons(CcConstValues.PAGE_UP);
        final LaunchButton pageDownButton = hwElements.getButtons(CcConstValues.PAGE_DOWN);
        pageUpButton.bindLight(this, this::canPageNavigateBackward);
        pageDownButton.bindLight(this, this::canPageNavigateForward);
        pageUpButton.bindRepeatHold(this, this::navigateBackward);
        pageDownButton.bindRepeatHold(this, this::navigateForward);
    }
    
    private RgbState canPageNavigateBackward() {
        if (shiftState.get()) {
            return cursorDevice.hasPrevious().get() ? RgbState.DIM_WHITE : RgbState.OFF;
        }
        return deviceRemotes.canGoBack() ? RgbState.DIM_WHITE : RgbState.OFF;
    }
    
    private RgbState canPageNavigateForward() {
        if (shiftState.get()) {
            return cursorDevice.hasNext().get() ? RgbState.DIM_WHITE : RgbState.OFF;
        }
        return deviceRemotes.canGoForward() ? RgbState.DIM_WHITE : RgbState.OFF;
    }
    
    private void navigateBackward() {
        if (shiftState.get()) {
            cursorDevice.selectPrevious();
        } else {
            deviceRemotes.selectPreviousPage();
        }
        displayControl.cancelTemporary();
    }
    
    private void navigateForward() {
        if (shiftState.get()) {
            cursorDevice.selectNext();
        } else {
            deviceRemotes.selectNextPage();
        }
        displayControl.cancelTemporary();
    }
    
    @Override
    protected void onActivate() {
        super.onActivate();
        deviceRemotes.setActive(true);
    }
    
    @Override
    protected void onDeactivate() {
        super.onDeactivate();
        deviceRemotes.setActive(false);
    }
}

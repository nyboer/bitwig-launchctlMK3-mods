package com.bitwig.extensions.controllers.novation.lcxl3custom.layer;

import java.util.ArrayList;
import java.util.List;

import com.bitwig.extension.controller.api.CursorDevice;
import com.bitwig.extension.controller.api.CursorRemoteControlsPage;
import com.bitwig.extension.controller.api.Parameter;
import com.bitwig.extensions.controllers.novation.lcxl3custom.LaunchControlXlHwElements;
import com.bitwig.extensions.controllers.novation.lcxl3custom.bindings.DisableBinding;
import com.bitwig.extensions.controllers.novation.lcxl3custom.bindings.DisplayId;
import com.bitwig.extensions.controllers.novation.lcxl3custom.bindings.LightValueBindings;
import com.bitwig.extensions.controllers.novation.lcxl3custom.bindings.ParameterDisplayBinding;
import com.bitwig.extensions.controllers.novation.lcxl3custom.bindings.RelativeEncoderBinding;
import com.bitwig.extensions.controllers.novation.lcxl3custom.control.LaunchRelativeEncoder;
import com.bitwig.extensions.controllers.novation.lcxl3custom.display.DisplayControl;
import com.bitwig.extensions.controllers.novation.lcxl3custom.display.GradientColor;
import com.bitwig.extensions.framework.Layer;
import com.bitwig.extensions.framework.values.BasicStringValue;

class Remotes {
    /** Selected remote page: red, brightness follows the value. */
    public static final GradientColor PAGE_A_COLOR =
        GradientColor.generateWithFloor(0x7F, 0x00, 0x00, GradientColor.SEQ_N, 0.08);
    /** Following remote page: yellow, brightness follows the value. */
    public static final GradientColor PAGE_B_COLOR =
        GradientColor.generateWithFloor(0x7F, 0x6A, 0x00, GradientColor.SEQ_N, 0.08);

    private String[] devicePageNames;
    private int devicePageIndex = 0;
    private int devicePage2Index = 0;
    private int devicePageCount = 0;
    private boolean active;
    private final BasicStringValue devicePageName = new BasicStringValue();
    private final CursorRemoteControlsPage remotes;
    private final CursorRemoteControlsPage remotes2;
    private final BasicStringValue deviceName = new BasicStringValue("");
    private final List<DisableBinding> disableBindings = new ArrayList<>();
    
    public Remotes(final CursorDevice cursorDevice) {
        this.remotes = cursorDevice.createCursorRemoteControlsPage(8);
        this.remotes2 = cursorDevice.createCursorRemoteControlsPage("PAGE2", 8, null);
        remotes.pageNames().addValueObserver(this::handleDevicePages);
        remotes.selectedPageIndex().addValueObserver(this::handleDevicePageIndex);
        remotes.pageCount().addValueObserver(this::updatePageCount);
        remotes2.selectedPageIndex().addValueObserver(this::handleDevicePage2Index);
        cursorDevice.name().addValueObserver(deviceName::set);
    }
    
    private void handleDevicePage2Index(final int index) {
        devicePage2Index = index;
        updateDevicePageName(true);
    }
    
    /**
     * Custom layout: two 4x2 grids on encoder rows 1 and 2.
     * <pre>
     *   cols 0-3 (left grid)            cols 4-7 (right grid)
     *   row 0: page A remotes 1-4       page B remotes 1-4
     *   row 1: page A remotes 5-8       page B remotes 5-8
     * </pre>
     * Page A is the selected remote page (red LEDs), page B the following page (yellow LEDs).
     */
    public void bind(final Layer layer, final LaunchControlXlHwElements hwElements,
        final DisplayControl displayControl) {
        for (int i = 0; i < 8; i++) {
            final int row = i / 4;
            final int col = i % 4;
            final LaunchRelativeEncoder pageAEncoder = hwElements.getRelativeEncoder(row, col);
            final LaunchRelativeEncoder pageBEncoder = hwElements.getRelativeEncoder(row, col + 4);

            final Parameter parameter = this.getParameter(i);
            layer.addBinding(new ParameterDisplayBinding(
                new DisplayId(pageAEncoder.getTargetId(), displayControl), deviceName, parameter));
            layer.addBinding(new RelativeEncoderBinding(parameter, pageAEncoder));
            layer.addBinding(new LightValueBindings(parameter, pageAEncoder.getLight(), PAGE_A_COLOR));

            final Parameter parameter2 = getParameter2(i);
            final RelativeEncoderBinding pageBEncoderBinding = new RelativeEncoderBinding(parameter2, pageBEncoder);
            final ParameterDisplayBinding pageBDisplayBinding = new ParameterDisplayBinding(
                new DisplayId(pageBEncoder.getTargetId(), displayControl), deviceName, parameter2);
            final LightValueBindings pageBLightBinding =
                new LightValueBindings(parameter2, pageBEncoder.getLight(), PAGE_B_COLOR);

            layer.addBinding(pageBEncoderBinding);
            layer.addBinding(pageBDisplayBinding);
            layer.addBinding(pageBLightBinding);

            disableBindings.add(pageBEncoderBinding);
            disableBindings.add(pageBDisplayBinding);
            disableBindings.add(pageBLightBinding);
        }
    }
    
    private void updatePageCount(final int count) {
        this.devicePageCount = count;
        updateRow2Layer();
        if (devicePageIndex == devicePage2Index && devicePageCount > 1) {
            if (devicePageIndex + 1 < this.devicePageCount) {
                this.devicePage2Index = devicePageIndex + 1;
            } else {
                this.devicePage2Index = 0;
            }
            this.remotes2.selectedPageIndex().set(devicePage2Index);
        }
    }
    
    private void updateRow2Layer() {
        final boolean isRow2Active = active && devicePageCount > 1 && devicePageIndex + 1 < devicePageCount;
        disableBindings.forEach(binding -> binding.setDisabled(!isRow2Active));
    }
    
    private void handleDevicePages(final String[] pages) {
        this.devicePageNames = pages;
        updateDevicePageName(true);
    }
    
    private void handleDevicePageIndex(final int selectedPageIndex) {
        this.devicePageIndex = selectedPageIndex;
        final int page2Index = selectedPageIndex + 1 < devicePageCount ? selectedPageIndex + 1 : 0;
        this.remotes2.selectedPageIndex().set(page2Index);
        devicePage2Index = page2Index;
        updateRow2Layer();
        updateDevicePageName(false);
    }
    
    private void updateDevicePageName(final boolean handleEmpty) {
        if (this.devicePageNames != null && devicePageIndex < this.devicePageNames.length && devicePageIndex != -1) {
            if (devicePageIndex == devicePage2Index || devicePageIndex + 1 >= devicePageNames.length
                || devicePage2Index == -1) {
                this.devicePageName.set(this.devicePageNames[devicePageIndex]);
            } else {
                this.devicePageName.set(
                    "%s/%s".formatted(
                        devicePageNames[Math.min(devicePageIndex, devicePageNames.length - 1)],
                        devicePageNames[Math.min(devicePage2Index, devicePageNames.length - 1)]));
            }
        } else if (handleEmpty) {
            this.devicePageName.set("No Page");
        }
    }
    
    public void setActive(final boolean active) {
        this.active = active;
        if (active) {
            updateRow2Layer();
        }
    }
    
    public Parameter getParameter(final int index) {
        return remotes.getParameter(index);
    }
    
    public Parameter getParameter2(final int index) {
        return remotes2.getParameter(index);
    }
    
    public BasicStringValue getDevicePageName() {
        return devicePageName;
    }
    
    public boolean canGoBack() {
        return devicePageIndex > 0;
    }
    
    public boolean canGoForward() {
        return devicePageNames != null && devicePageNames.length > 0 && devicePageIndex != devicePageCount - 1;
    }
    
    public void selectPreviousPage() {
        this.remotes.selectPreviousPage(false);
    }
    
    public void selectNextPage() {
        this.remotes.selectNextPage(false);
    }
}

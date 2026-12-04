package com.bitwig.extensions.controllers.novation.lcxl3custom.bindings;


import com.bitwig.extensions.controllers.novation.lcxl3custom.display.DisplayControl;

public record DisplayId(int index, DisplayControl display) {
    //
    
    @Override
    public boolean equals(final Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        
        final DisplayId displayId = (DisplayId) o;
        return index == displayId.index;
    }
    
    @Override
    public int hashCode() {
        return index;
    }
}

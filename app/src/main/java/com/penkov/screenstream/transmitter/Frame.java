package com.penkov.screenstream.transmitter;

import androidx.annotation.NonNull;

public class Frame
{
    // The frame binary data
    private final byte[] fData;

    // Frame parameters
    private final boolean isKeyFrame;

    public Frame (@NonNull byte[] data, int offset, int length, boolean isKeyFrame)
    {
        // Copy the frame data
        fData = new byte[length];
        System.arraycopy(data, offset, fData, 0, length);

        // Set frame parameters
        this.isKeyFrame = isKeyFrame;
    }

    public boolean isKeyFrame() {
        return this.isKeyFrame;
    }

    public byte[] getData() {
        return this.fData;
    }

    public int getSize() {
        return fData.length;
    }
}

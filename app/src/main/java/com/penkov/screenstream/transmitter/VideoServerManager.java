package com.penkov.screenstream.transmitter;

public class VideoServerManager
{
    public final String TAG = this.getClass().getSimpleName();

    private static VideoServerManager instance = null;

    private VideoServer videoServer = null;

    private FrameBuffer frameBuffer = null;


    public static synchronized VideoServerManager getInstance()
    {
        if (instance == null)
            instance = new VideoServerManager();

        return instance;
    }

    private VideoServerManager() { }

    public synchronized void startServer(int port)
    {
        if (videoServer != null)
            return;

        frameBuffer = new FrameBuffer(100_000_000);

        videoServer = new VideoServer();
        videoServer.startServer(port, frameBuffer);
    }

    public synchronized FrameBuffer getFrameBuffer()
    {
        return this.frameBuffer;
    }

    public synchronized void killServer() throws InterruptedException
    {
        if (videoServer == null)
            return;

        videoServer.stopServer();
        videoServer = null;
    }
}

package panoply.network;

import java.io.*;
import java.net.*;

public class NetworkPing implements Runnable {
    InetAddress target;
    int interval;
    
    public NetworkPing(InetAddress addr, int time) {
	target = addr;
	interval = time;
    }

    public void run() {
	pingAddress();

    }

    native void pingAddress();



}

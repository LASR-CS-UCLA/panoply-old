
package panoply.discovery;

import java.io.*;
import java.lang.*;
import java.net.*;
import java.util.*;

import net.sourceforge.jpcap.net.*;
import net.sourceforge.jpcap.capture.*;

import panoply.client.QEDClient;
import panoply.iface.*;
import panoply.util.*;
import panoply.network.*;
import panoply.sphere.*;

/**
 * The Discovery Client listens for spheres and tells panoply
 * about them.
 */
public class DiscoveryClient extends EventObject implements Runnable, SphereListener {
    
    // -1 := listen indefinitly
    private int PACKET_COUNT = -1;
    private static final String FILTER = " ";
    private Vector listeners;
    private Vector connectedNetworks;
    private Hashtable spheres;

    private SphereManager sphereMgr;
    private SphereHandle localSphere;
    
    private long sphereTimeout = 15000; //timeout networks in 15 secs
    private long sphereRenotification = 10000; // 10 seconds
    
    private DiscoveryMessage disMsg = new DiscoveryMessage();
    
    public SyncPacketCapture pc;
    public SphereNotifier sn;
    private WirelessConfig wl;
    public Thread ct;
    boolean die = false;

    public DiscoveryClient(SphereHandle local) {
	super(new Object());
	localSphere = local;
	spheres = new Hashtable();
	sphereMgr = new SphereManager();
	connectedNetworks = new Vector();
	listeners = new Vector();
    }


    public void close() {
	if(die==false) {
	    die=true;
	    //pc.close();
	    //sn.close();
	    //wl.setMonitor(false);
	}
    }
    
    
    /**
   * Part of the Runnable interface. This will setup and start the
   * Discovery client listening for packets specified by FILTER.
   */
    public void run() {
	die = false;
	sn = new SphereNotifier(sphereRenotification);
	sn.addListener(this);
	(new Thread(sn)).start();
	try {
	    //	    Runtime.getRuntime().exec("/home/kfe/qed/wificontroller/wfcontroller.sh");
	    //Thread.sleep(2000);
	    
	    ServerSocket srvsock = new ServerSocket(2011);
	    
	    
	    DatagramSocket ds = new DatagramSocket();
	    DatagramPacket dp =
		new DatagramPacket("s".getBytes(), 1, 
				   InetAddress.getByName("127.0.0.1"), 10011);
	    ds.send(dp);
	    ds.close();
	    System.out.println("Waiting for connection from wificontroller.");
	    Socket connection = srvsock.accept();
	    BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream()));
	    Network innet;
	    while(!die) {
	       
		while(br.ready()) {
		    innet = Network.readIn(br.readLine());
		    if(innet != null) { 
			innet.touch(); 
			heardPhysicalSphere(new SphereHandle(innet));
		    }
		    Thread.yield();
		}
		Thread.sleep(1000);
	    }

	}catch(Exception e) {e.printStackTrace();}
    }

    

    
  /**
   * Implements the SphereListener interface
   */
    public void heardPhysicalSphere(SphereHandle sphere) {
	long t = (new Date()).getTime();
	SphereHandle tmp;
	
	//Network sphere = processPacket(packet);

	if(sphere!=null) {
	    System.out.println("Got network info" + sphere);
	    
	    if (!sphereMgr.containsLocalSphere(sphere)) {
		System.out.println("Adding sphere to vector");
		sphereMgr.addLocalSphere(sphere);
		//connectedNetworks = disMsg.get();
	    }
	    else sphereMgr.touchLocalSphere(sphere);
	}
	// clean up spheres list
    
	try {
	    for (Enumeration e = sphereMgr.getLocalSpheres().elements(); e.hasMoreElements();) {
		tmp = ((SphereHandle)e.nextElement());
		if ((t - tmp.getNetwork().getTime()) > sphereTimeout) {
		    System.out.println("Deleting old sphere.");
		    sphereMgr.delLocalSphere(tmp);

		}
	    }
	}
	catch (Exception e) {
	    e.printStackTrace();
	}
	disMsg.set(sphereMgr.getLocalSpheres());
	
	notifyListeners();
	
    }


  /**
   * Get the sphere timeout
   * @return time until sphere is removed from list
   */
  public long getSphereTimeout() { return sphereTimeout; }
  /**
   * Set the sphere timeout
   * @param t time until sphere is removed from list
   */
  public void setSphereTimeout(long t) { sphereTimeout = t;}
	
  /**
   * Get the sphere renotification
   * @return time between renotifications
   */
  public long getSphereRenotification() { return sphereRenotification; }
  /**
   * Set the sphere renotification
   * @param t is the time between renotifications
   */
  public void setSphereRenotification(long t) { sphereRenotification = t;}
	



    /**
   * Register a listener. This should be done by QEDClient.
   *
   * @param el is the listner to register
   */
    //public void addDiscoveryListener(QEDClient q) { listeners.add(q); }
	public void addDiscoveryListener(Object q) { listeners.add(q); }

  /**
   * Unregister a listener.
   *
   * @param el is the listener to unregister
   */
	//  public void removeDiscoveryListener(QEDClient q) { listeners.remove(q); }
  public void removeDiscoveryListener(Object q) { listeners.remove(q); }

  /**
   * Call this once we see a new network
   *
   * @param s network name to pass to the QEDClient
   */
    public void notifyListeners() {

	for (int i = 0; i < listeners.size(); i++) {
	    Interface q = (Interface) listeners.elementAt(i);
	    //QEDClient q = (QEDClient) listeners.elementAt(i);

	    q.handleDiscoveryEvent(disMsg);
	}

    }
    
    /**
     * EventObject's getSource implementation returns self as source
     *
     * @return this source
     */
    public Object getSource() { return this; }
    
}


class SphereNotifier implements Runnable {
    long notifySphereTimeout = 0;
    DiscoveryClient dc = null;
    boolean die = false;
    public SphereNotifier(long notificationInterval) {
	notifySphereTimeout = notificationInterval;
    }
    
    public void addListener(DiscoveryClient client) {
	dc = client;
    }
    
    public void close() {
	die = true;
    }
    
    public void run() {
	while(!die) {
	    try {
	    Thread.sleep(notifySphereTimeout);
	    } catch (Exception e){e.printStackTrace();}
	    if(!die) if(dc!=null) dc.heardPhysicalSphere(null);
	}
    }
    

}





/*
private class Sphere {

private String sphere;
private int time;

public Sphere(String s, int t) {
sphere = s;
time = t;
}

public synchronized String getSphere() {
return sphere;
}
public synchronized void setSphere(String s) {
sphere = s;
}
public synchronized int getTime() {
return time;
}
public synchronized void setTime(int t) {
time = t;
}

}
*/


/**
 * The PacketHandler does all the work. It takes action when a packet
 * is received. What this action is will be determined in a little
 * bit. // should eventually extend eventobject and implement runnable
 */
//class PacketHandler implements PacketListener {
  // a list of all the sphers we have seen recently.
//  private static Vector spheres;

  /**
   * Part of the PackedtListener Interface. Called when packets are
   * received.
   */
/*
	public void packetArrived(Packet packet) {
    // we know it must be a TCP packet because of the filter.
    UDPPacket udpP = (UDPPacket) packet;
		byte[] data = new byte[udpP.getUDPData().length -20];
		System.arraycopy( udpP.getUDPData(), 20, data, 0, data.length);
		
		System.out.println
("");
		System.out.println("----- data length should be: " + (udpP.getUDPData().length -20));

		System.out.println("Data: " + new String(udpP.getUDPData()));

		System.out.println("Data: " + udpP.toColoredString(true));

		System.out.println("Realy Data: " + new String(data) + ".");
		
  }

}


*/

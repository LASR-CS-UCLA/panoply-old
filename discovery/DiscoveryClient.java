
package panoply.discovery;

import java.io.*;
import java.lang.*;
import java.net.*;
import java.util.*;

import panoply.client.*;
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

    private SphereManager sphereMgr; //manages the collection of spheres
    private SphereHandle localSphereHandle; //the local sphere handle
    private Sphere localSphere;
    private long sphereTimeout = 15000; //timeout networks in 15 secs
    private long sphereRenotification = 10000; // 10 seconds
    
    private DiscoveryMessage disMsg = new DiscoveryMessage();
    
    public SphereNotifier sn;
    private WirelessConfig wl;
    public Thread ct;
    boolean die = false;
    boolean stop = false;
    boolean started = false;

    //For joining a network
    boolean join = false;
    boolean joined = false;
    Network joinnet = null;


    public DiscoveryClient(Sphere local) {
	super(new Object());
	localSphere = local;
	localSphereHandle = localSphere.getLocalHandle();
	sphereMgr = new SphereManager();
	connectedNetworks = new Vector();
	listeners = new Vector();
	localSphere.registerListener(SphereEvent.DISCOVERY_EVENT, SphereEvent.EVERY, localSphereHandle, new SphereEventListener() {
		public void eventReceived(Sphere receiver, SphereHandle lh, SphereEvent event) {
		    SphereDiscoveryEvent sde = (SphereDiscoveryEvent) event;
		    if(sde.discoverytype == SphereDiscoveryEvent.RESTART_DISCOVERY) {
			go();

		    
		    }

		}

	    });
    }


    public void close() {
	if(die==false) {
	    die=true;
	    //pc.close();
	    //sn.close();
	    //wl.setMonitor(false);
	}
    }
    
    public void stop() {
	stop = true;
    }

    public void join(Network net) {
	sphereMgr.disconnect();
	join = true;
	joined = false;
	joinnet = net;

    }

    public void join(SphereHandle sh) {
	sphereMgr.disconnect();
	join = true;
	joined = false;
	joinnet = sh.getNetwork();
	sphereMgr.setPhysicalSphere(sh);
    }

    
    public void go() {
	sphereMgr.disconnect();
	sphereMgr.clearLocalSpheres();
	disMsg.set(sphereMgr.getLocalSpheres());
	notifyListeners();
	stop = false;
	join = false;
	joined = false;

    }
    
    /**
   * Part of the Runnable interface. This will setup and start the
   * Discovery client listening for packets specified by FILTER.
   */
    public void run() {
	die = false;
	//sn = new SphereNotifier(sphereRenotification);
	//sn.addListener(this);
	byte cbuf[] = new byte[1500];
	String wlconfigstr;
	//(new Thread(sn)).start();
	try {
	    Socket sock = new Socket("127.0.0.1",10011);
	    //	    BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(sock.getOutputStream()));
	    sock.getOutputStream().write("i".getBytes());
	    sock.getOutputStream().flush();
	    started = true;
	    System.out.println("Waiting for connection from wificontroller.");
	    NetworkInputStream nis = new NetworkInputStream(sock.getInputStream());
	    Network innet;
	    int nislen = 0;
	    while(!die) {
		while(started && !stop && !die && !join && !joined) {
		    while(started && nis.available()>2 && !stop && !die && !join && !joined) {
			//System.out.println("Reading in network desc.");
			nislen = nis.read(cbuf,0,1500);
			//System.out.println("Parsing network desc.");
			innet = Network.readIn(new String(cbuf,0,nislen));
			if(innet != null) { 
			    innet.touch(); 
			    //System.out.println("Handling network.");
			    heardPhysicalSphere(new SphereHandle(innet));


			}
			Thread.yield();
		    }
		    if(!stop && !join && !die && nis.available()<2) Thread.sleep(1000);
		}
		
		//System.out.println("Checking for stop.");
		if(stop) {
		    //System.out.println("Writing stop to the wificontroller.");
		    sock.getOutputStream().write("x".getBytes());
		    sock.getOutputStream().flush();
		    started = false;

		}
		//System.out.println("Checking for join.");
		if(join) {

		    wlconfigstr = new String("j"+joinnet.joinArgs()+",|");
		    //System.out.println("Joining network " + wlconfigstr);
		    sock.getOutputStream().write(wlconfigstr.getBytes());
		    sock.getOutputStream().flush();
		    join = false;
		    joined = true;
		    sphereMgr.disconnect();
		}

		if((stop || joined) && !die && !join && sphereMgr.isConnected()) {
		    InputStream ist = sock.getInputStream();
		    System.out.println("Connected to local network.");
		    while(ist.available()>0) ist.read(cbuf,0,ist.available() > 1500 ? 1500 : ist.available());
		    String pingcmd = new String("pi," + NetworkUtils.getDefaultGateway(PanoplyClient.getProperty("NetworkDevice")).toString().substring(1)+",t,500|");
		    localSphereHandle.deliverEvent(new SphereDiscoveryEvent(SphereDiscoveryEvent.PHYSICAL_SPHERE_JOINED,new SphereHandle[] {
			sphereMgr.getPhysicalSphere()
		    }),null);
		    sock.getOutputStream().write(pingcmd.getBytes());
		    long t1=0, t2=0;
		    cbuf = new byte[1500];
		    int bytesread =0;
		    long diff =0;
		    while((stop || joined) && !die && !join) {
			t2 = (new Date()).getTime();
			bytesread = ist.read(cbuf,0,ist.available());
			//System.out.println( new String(cbuf));
			diff = t2-t1;
			//System.out.println("bytesread: " + bytesread + " diff: " + diff);
			if(t1 != 0) {
			    if((t2-t1) > 2000 && bytesread == 0)  {
				//System.out.println("t1: " + t1 + " t2: " + t2); 
				System.out.println("Lost connection to network, attempt to rediscover.");
				go(); 
			    }
			}
			if(bytesread > 0 || t1==0)
			    t1 = t2;
			Thread.sleep(500);
		    }
		

	    }
		
		//System.out.println("Checking for network join.");
		if(!die && !stop && !joined && !join) {
		    nis.skip(nis.available());
		    //System.out.println("Writing start to the wificontroller.");
		    sock.getOutputStream().write("s".getBytes());
		    sock.getOutputStream().flush();
		    started = true;
		}
		
	    }
	    //System.out.println("Writing quit to the wificontroller.");
	    sock.getOutputStream().write("q".getBytes());
	    sock.getOutputStream().flush();
	}catch(Exception e) {e.printStackTrace();}
    }

    

    
  /**
   * Implements the SphereListener interface
   */
    public void heardPhysicalSphere(SphereHandle sphere) {
	long t = (new Date()).getTime();
	SphereHandle tmp;
	
	if(sphere!=null) {
	    if (!sphereMgr.containsLocalSphere(sphere)) {
		sphereMgr.addLocalSphere(sphere);
	    }
	    else sphereMgr.touchLocalSphere(sphere);
	}
	// clean up spheres list
    
	try {
	    for (Enumeration e = sphereMgr.getLocalSpheres().elements(); e.hasMoreElements();) {
		tmp = ((SphereHandle)e.nextElement());
		if ((t - tmp.getNetwork().getTime()) > sphereTimeout) {
		    //System.out.println("Deleting old sphere.");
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


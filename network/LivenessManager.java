package panoply.network;

import panoply.client.*;
import panoply.sphere.*;

import java.io.*;
import java.net.*;
import java.util.*;

public class LivenessManager implements Runnable {
    
    PingPolicy pingpolicy = null;
    Socket netcon; //socket to the network controller
    SphereHandle local; //local sphere handle
    SphereManager sphereMgr; //the local sphere manager
    boolean die = false;

    //main constructor
    public LivenessManager(Socket sock, SphereHandle lsh, SphereManager sm) {
	netcon = sock;
	local = lsh;
	sphereMgr = sm;
	
	String policyname = PanoplyClient.getProperty("LivenessManagerPingPolicy");
	if(policyname == null) pingpolicy = new PingPolicy(); //use default 
	                                      //if nothing else is specfied

	else {
	    try {
	    Class policyclass = Class.forName(policyname);
	    pingpolicy = (PingPolicy) policyclass.newInstance();
	    } catch (Exception e) {System.err.println("LivenessManager: Failure loading policy class: " + policyname); }
	}
	
    }

    public void run() {
	byte cbuf[] = null;
	int sleepinterval = pingpolicy.getSleepInterval();
	int bytesread = 0;
	try {
	    InputStream ist = netcon.getInputStream();
	    System.out.println("Connected to local network.");
	    ist.skip(ist.available());
	    
	    
	    //generate ping command to network controller
	    String pingcmd = new String("pi," + NetworkUtils.getDefaultGateway(PanoplyClient.getProperty("NetworkDevice")).toString().substring(1)+",t,"+pingpolicy.getInterval()+",|");
	    
	    //send a message to the local sphere indicating we've joined a network
	    local.deliverEvent(new SphereDiscoveryEvent(SphereDiscoveryEvent.PHYSICAL_SPHERE_JOINED,new SphereHandle[] {
		sphereMgr.getPhysicalSphere()
	    }),null);
	    
	    //start the pinger
	    netcon.getOutputStream().write(pingcmd.getBytes());
	    
	    cbuf = new byte[1500];
	    
	    do {
		bytesread = ist.read(cbuf,0,ist.available());
		if(!pingpolicy.processPing(cbuf,bytesread)) {

		    System.out.println("LivenessManager: Lost connection to network, attempting to rediscover.");
		    SphereDiscoveryEvent sde = new SphereDiscoveryEvent(3,null);
		    local.deliverEvent(sde,null);
		    ist = null;
		    netcon = null;
		    return;
		}
		try {
		Thread.sleep(sleepinterval);
		} catch (InterruptedException ie) {};
	    } while(!die);
	    ist = null;
	} catch (IOException ie) {
	    System.err.println("LivenessManager: exception handling network liveness.");
	}
	
	netcon = null;
	return;
    }

    public void kill() {
	die = true;
    }
    


}

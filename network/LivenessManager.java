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
	int bytesavailable = 0;
	try {
	    InputStream ist = netcon.getInputStream();
	    System.out.println("Connected to local network.");
	    bytesavailable = ist.available();
	    while(bytesavailable > 0) { //flush socket buffer
		ist.read(cbuf,0,bytesavailable > 1500 ? 1500 : bytesavailable);
		bytesavailable = ist.available();
	    }
	    
	    
	    //generate ping command to network controller
	    String pingcmd = new String("pi," + NetworkUtils.getDefaultGateway(PanoplyClient.getProperty("NetworkDevice")).toString().substring(1)+",t,"+pingpolicy.getInterval()+",|");
	    
	    //send a message to the local sphere indicating we've joined a network
	    local.deliverEvent(new SphereDiscoveryEvent(SphereDiscoveryEvent.PHYSICAL_SPHERE_JOINED,new SphereHandle[] {
		sphereMgr.getPhysicalSphere()
	    }),null);
	    
	    //start the pinger
	    netcon.getOutputStream().write(pingcmd.getBytes());
	    
	    long t1=0, t2=0;
	    cbuf = new byte[1500];
	    int bytesread =0;
	    long diff =0;
	    
	    do {
		t2 = (new Date()).getTime();
		bytesread = ist.read(cbuf,0,ist.available());
		diff = t2-t1;
		if(t1 != 0) {
		    if((t2-t1) > 2000 && bytesread == 0)  {
			System.out.println("LivenessManager: Lost connection to network, attempting to rediscover.");
			SphereDiscoveryEvent sde = new SphereDiscoveryEvent(3,null);
			local.deliverEvent(sde,null);
			die = true;
			ist = null;
			netcon = null;
			return;
		    }
		}
		if(bytesread > 0 || t1==0)
		    t1 = t2;
		try {
		Thread.sleep(500);
		} catch (InterruptedException ie) {};
	    } while(!die);
	    ist = null;
	} catch (IOException ie) {
	    System.err.println("LivenessManager: exception handling network liveness.");
	}
	
	netcon = null;
	return;
    }

    
    


}

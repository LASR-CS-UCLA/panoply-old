package panoply.policy;

import java.util.*;

import panoply.network.*;
import panoply.discovery.*;
import panoply.client.*;
import panoply.sphere.*;
import panoply.log.*;

/**
 */

public class FrontierJoin extends Policy {
    int min = -1;
    int net = -1;
    int stats[];
    long window;
    long timeout; //timeout indicates after how long we should reset our state
    long begin = 0;
    boolean justjoined = false;

    public FrontierJoin() {
	window = PanoplyClient.getIntProperty("FrontierJoinWindow",5000);
	timeout = PanoplyClient.getIntProperty("FrontierJoinTimeout",10000);
    }
    
   /**
    */
    
    protected Policy getInstance() {
	return this;
    }
    
    public int discoveryEvent(Vector spheres) {
	long time = System.currentTimeMillis();
	int i = 0;
	if(spheres.size()<1) return -1;
	if(time - begin > timeout) {
	    min = -1;
	    begin = time;
	    justjoined = false;
	    return -1;
	}

	
	if(time - begin > window) {
	    min = -1;
	}
	
	for(i = 0; i<spheres.size(); i++) {
	    Network netdesc = ((SphereHandle) (spheres.elementAt(i))).getNetwork();
	    stats = (int[]) SphereLog.get(netdesc.getMAC());
	    //find the first network that we've not seen before
	    if(stats == null) { 
		min = i;
		break;
	    }
		
	}
	
	//if we've seen everything, pick one we've tested the least
	if(min == -1) {
	    for(i = 0; i<spheres.size(); i++) {
		Network netdesc = ((SphereHandle) (spheres.elementAt(i))).getNetwork();
		stats = (int[]) SphereLog.get(netdesc.getMAC());
		//find the first network that we've not seen before
		if(min == -1) { net = stats[1]; min = i; }
		else if(stats[1] < net) { net = stats[1]; min = i; }
		
	    }

	}

	if(((time - begin) > window) && min >-1 && !justjoined) {

	    net = min;
	    min = -1;
	    justjoined = true;
	    begin = 0;
	    Network netdesc = ((SphereHandle) (spheres.elementAt(net))).getNetwork();
	    stats = (int[]) SphereLog.get(netdesc.getMAC());
	    
	    if(stats!=null) stats[1]++;
	    else stats = new int[]{0,1};
	    SphereLog.put(netdesc.getMAC(),stats);
	    
	    SphereLog.flush();
	    System.out.println("Joining network " + netdesc.networkName() + " conn " + stats[0] + " tried " + stats[1]);
	    
	    for(i = 0; i<spheres.size(); i++) {
		netdesc = ((SphereHandle) (spheres.elementAt(i))).getNetwork();
		stats = (int[]) SphereLog.get(netdesc.getMAC());
		//find the first network that we've not seen before
		if(stats!=null) System.out.println(netdesc.networkName() + " connected " + stats[0] + " tried " + stats[1]);
		
	    }
	    
	    return net;
	    

	}
	return -1;
    }
}

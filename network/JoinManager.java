package panoply.network;

import panoply.client.*;
import panoply.sphere.*;
import panoply.log.*;


public class JoinManager implements Runnable {
    int timeout = PanoplyClient.getIntProperty("JoinManagerTimeout",10000);
    SphereManager sphereMgr = null;
    SphereHandle local;
    public boolean dead = false;
    int stats[];
    public JoinManager(SphereManager sm, SphereHandle ls) {
	sphereMgr = sm;
	local = ls;
	
    }
    
    public void run() {
	try {
	    dead = false;
	    Thread.sleep(timeout);
	    if(!sphereMgr.isConnected()) {
		System.out.println("JoinManager: Failed to join network, returning to discovery mode.");
		dead = true;
		SphereDiscoveryEvent sde = new SphereDiscoveryEvent(3,null);
		local.deliverEvent(sde,null);
		
		
	    }
	    else {
		String MAC = sphereMgr.getPhysicalSphere().getNetwork().getMAC();
		System.out.println("Updating MAC entry for " + MAC);
		stats = (int []) SphereLog.get(MAC);
		stats[0]++;
		SphereLog.put(MAC,stats);
	    }
	} catch (Exception e) {e.printStackTrace();}
    }
}

package panoply.sphere;

import java.util.*;

import panoply.discovery.*;
import panoply.network.*;

public class SphereManager {
    protected boolean isConnected = false;
    protected boolean isLocallyConnected = false;
    protected Vector localSpheres;
    protected Vector homeSpheres;
    protected Vector connectedSpheres;
    
    public SphereManager() {
	localSpheres = new Vector();
	homeSpheres = new Vector();
	connectedSpheres = new Vector();
    }
    
    
    public synchronized void registerLocalSpheres(Vector incominglocals) {
	localSpheres = incominglocals;
    }

    public synchronized Vector getLocalSpheres() {
	return localSpheres;
    }
    
    public synchronized void addLocalSphere(SphereHandle net) {
	localSpheres.addElement(net);
    }
    public synchronized void delLocalSphere(SphereHandle net) {
	localSpheres.remove(net);
    }
    
    public synchronized void clearLocalSpheres() {
	localSpheres.clear();

    }

    public synchronized boolean containsLocalSphere(SphereHandle net) {
	return localSpheres.contains(net);
    }

    public synchronized void touchLocalSphere(SphereHandle net) {
	((SphereHandle )localSpheres.elementAt(localSpheres.indexOf(net))).touch();

    }

    public synchronized void setDHCPSphere(byte mac[]) {
	Network net;
	for(Enumeration spheres = localSpheres.elements() ; spheres.hasMoreElements(); ) {
	    net = ((SphereHandle) spheres.nextElement()).getNetwork();
	    if(net.hasMac(mac)) { 
		net.setDHCP(true);
		System.out.println("Set DHCP flag for network.");
	    }
	}
    }

    public synchronized void setDHCPSphere(String essid, int channel) {
	Network net;
	for(Enumeration spheres = localSpheres.elements() ; spheres.hasMoreElements(); ) {
	    net = ((SphereHandle) spheres.nextElement()).getNetwork();
	    if(net.networkName().equals(essid) && 
	       net.networkChannel()==channel) { 
		net.setDHCP(true);
		System.out.println("Set DHCP flag for network.");
	    }
	}
    }
    
    
    public Vector getConnectedSpheres() {
	return connectedSpheres;
    }
    

}

package panoply.sphere;

import java.util.*;

import panoply.client.*;
import panoply.discovery.*;
import panoply.network.*;

public class SphereManager {
    protected boolean isConnected = false;
    protected boolean isLocallyConnected = false;
    protected Vector localSpheres;
    protected Vector homeSpheres;
    protected Vector connectedSpheres;
    protected SphereHandle physicalSphere; //our neighborhood network


    public SphereManager() {
	localSpheres = new Vector();
	homeSpheres = new Vector();
	connectedSpheres = new Vector();
	physicalSphere = null; 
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
	    /*
	      if(net.hasMac(mac)) { 
		net.setDHCP(true);
		System.out.println("Set DHCP flag for network.");
	    
		}
	    */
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
    
    public void setPhysicalSphere(SphereHandle sh) {
	physicalSphere = sh;
	setConnectedSphere(sh);
    }

    public void setConnectedSphere(SphereHandle sh) {
	connectedSpheres.addElement(sh);
    }

    
    public Vector getConnectedSpheres() {
	return connectedSpheres;
    }
    
    public boolean hasPhysicalConnection() {
	if(physicalSphere!=null && NetworkUtils.hasDefaultGateway(PanoplyClient.getProperty("NetworkDevice")))  { NetworkUtils.getDefaultGateway(PanoplyClient.getProperty("NetworkDevice")); return true; }
	else return false;
	
    }
    public boolean isConnected() {
	if(isConnected == true) return true;
	else isConnected = hasPhysicalConnection();
	return isConnected;
    }
    
    public void disconnect() {
	isConnected = false;
    }
   
    public SphereHandle getPhysicalSphere() {
	return physicalSphere;
	}

}

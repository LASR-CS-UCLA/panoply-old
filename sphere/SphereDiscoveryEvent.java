package panoply.sphere;

import java.io.*;
import java.net.*;

import panoply.network.*;

public class SphereDiscoveryEvent extends SphereEvent {
    
    public static final int PHYSICAL_SPHERE_JOINED = 0;
    public static final int PHYSICAL_SPHERE_LEFT = 1;
    public static final int ADVERTISED_SPHERES = 2;
    public static final int RESTART_DISCOVERY = 3;

    public int discoverytype;
    SphereHandle []discoveredspheres = null;
    
    public SphereDiscoveryEvent(int dtype, SphereHandle[] handles) {
	eventtype = DISCOVERY_EVENT;
	discoverytype = dtype;
	discoveredspheres = handles;
    }

    public void handler(Sphere referrer) {} 
    
    public static void main(String args[]) {
	SphereDiscoveryEvent sde = new SphereDiscoveryEvent((new Integer(args[0])).intValue(),null);
	Network localnet = new Network(0,"local",0);
	try {
	    localnet.setGateway(InetAddress.getByName("127.0.0.1"));
	}  catch (Exception e) {e.printStackTrace();}
	SphereHandle localhandle = new SphereHandle(localnet);
	localhandle.deliverEvent(sde,null);
    }
    
}


package panoply.sphere;

import java.io.*;

public class SphereDiscoveryEvent extends SphereEvent {
    
    public static int PHYSICAL_SPHERE_JOINED = 0;
    public static int PHYSICAL_SPHERE_LEFT = 1;
    public static int ADVERTISED_SPHERES = 2;
    

    protected int discoverytype;
    SphereHandle []discoveredspheres = null;
    
    public SphereDiscoveryEvent(int dtype, SphereHandle[] handles) {
	eventtype = DISCOVERY_EVENT;
	discoverytype = dtype;
	discoveredspheres = handles;
    }

    public void handler(Sphere referrer) {} 
    
}


package panoply.sphere;

import java.io.*;

public class SphereJoinEvent extends SphereEvent {
    SphereHandle child;
    
    public SphereJoinEvent(SphereHandle joiner) {
	child = joiner;
	eventtype = SphereEvent.JOIN_EVENT; 
    }

    public void handler(Sphere parent) { 
	//Do policy stuff, see if sphere is allowed to join

	//install firewall rules
	System.out.println("Sphere " + parent + " adding " + child);
	parent.addChild(child); //add the child
	child.confirmJoin(parent);
    };
    
    
}



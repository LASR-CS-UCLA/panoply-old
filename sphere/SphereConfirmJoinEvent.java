package panoply.sphere;

import java.io.*;

public class SphereConfirmJoinEvent extends SphereEvent {
    SphereHandle parent;
    
    public SphereConfirmJoinEvent(SphereHandle joiner) {
	parent = joiner;
	eventtype = SphereEvent.CONFIRM_JOIN_EVENT; 
    }
    
    public void handler(Sphere child) { 
	//Do policy stuff, see if sphere is allowed to join
	//install firewall rules
	//System.out.println("Sphere " + parent + " adding " + child);
	//child.addParent(parent); //add the child
	//child.notifyListeners(this);
    }
    
    
    
}



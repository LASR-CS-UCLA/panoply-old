package panoply.sphere;

import java.io.*;

public abstract class SphereEvent implements Serializable {
    
    static final int EVERY = -1;
    static final int ONCE = 1;

    static final int JOIN_EVENT = 0;
    static final int CONFIRM_JOIN_EVENT = 1;

    static final int NUM_EVENTS = 2;

    public int eventtype;
    
    public SphereEvent() {
	System.out.println("SphereEvent constuctor called.");
    }

    public void notify(Sphere s) {
	s.notifyListeners(this);
    }
    
    public int getEventType() {
	return eventtype;
    }
    
    
    public abstract void handler(Sphere referrer);
    
}



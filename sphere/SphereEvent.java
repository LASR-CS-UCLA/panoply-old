package panoply.sphere;

import java.io.*;

public abstract class SphereEvent implements Serializable {
    
    public static final int EVERY = -1;
    public static final int ONCE = 1;

    public static final int JOIN_EVENT = 0;
    public static final int CONFIRM_JOIN_EVENT = 1;
    public static final int DISCOVERY_EVENT = 2;

    static final int NUM_EVENTS = 3;

    public int eventtype;
    
    public SphereEvent() {
    }
    
    public void notify(Sphere s) {
	s.notifyListeners(this);
    }
    
    public int getEventType() {
	return eventtype;
    }
    
    
    public abstract void handler(Sphere referrer);
    
}



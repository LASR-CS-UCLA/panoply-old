package panoply.sphere;

import java.io.*;
import java.util.*;

public class SphereState extends HashMap {
    public static String JoinKey = new String("JOINING");
    public static String JoinedKey = new String("JOINED");
    
    public SphereState() {
	super();
    }
    

    public void setBoolKey(String key, boolean v) {
	if(containsKey(key)) remove(key);
	put(key,new Value(v));
    }
    
    public boolean getBoolKey(String key) {
	Boolean b =  (Boolean) ((Value) get(key)).val();
	return b.booleanValue();
    }
    
    


}


class Value {
    String s;
    Boolean b;
    
    public Value(String v) {
	s = v;
    }
    
    public Value (Boolean v) {
	b = v;
    }
    
    public Value (boolean v) {
	b = new Boolean(v);
    }
    
    public Object val() {
	if(s == null) return b;
	else return s;
    }
    
    public boolean equals(Object o) { 
	if(b == null) return s.equals(o);
	else return b.equals(o);
    }
}	

	


package panoply.log;

import panoply.sphere.*;
import java.io.*;
import java.util.*;

public class SphereLog {
    static FileInputStream fis;
    static FileOutputStream fos;
    static Hashtable sphereTable;
    static File fp;
    static {
	try { //create a new storage file if necessary
	    fp = new File("SphereHashMap.ser"); 
	    fp.createNewFile();
	    fis = new FileInputStream(fp); //open it up
	} catch (FileNotFoundException fe) {
	    System.out.println("SphereLog: Cannot open file \"SphereLog\"");
	} catch (IOException ie) { 
	    System.err.println("SphereLog: Cannot create file " + fp);
	}

	try { //read out a hashtable object, if we can
	ObjectInputStream ois = new ObjectInputStream(fis);
	sphereTable = (Hashtable) (ois.readObject());	
	System.out.println("SphereLog: read serialized hashtable");
	ois.close(); 
	} catch(IOException ie) { //if not, create a new hashtable
	    System.out.println("SphereLog: creating new hashtable");
	    sphereTable = new Hashtable(200);
	} catch(ClassNotFoundException cnfe) {cnfe.printStackTrace(); }
	
	finally {
	    try { //close up the input stream for now
		fis.close();
	    }catch (IOException ie) {System.err.println("SphereLog: error closing input stream."); }
	    } 
       
    }
    
    public SphereLog() {
    }

    //we could extend Hashtable instead, but since this is intended as
    //a static service class, we'd never get instantiated.

    public static void put(Object k, Object v) {
	sphereTable.remove(k);
	sphereTable.put(k,v);
    }

    public static Object get (Object k) {
	return sphereTable.get(k);
    }
    
    public static void markConnection(String key) {
	int stat[] = (int []) (get(key));
	if(stat == null) put(key,new int[]{1,0});
	else {
	    stat[0]++;
	    put(key,stat);
	}
    }
    
    public static void flush() {
	    
	try {
	fos = new FileOutputStream(fp);
	ObjectOutputStream oos = new ObjectOutputStream(fos);
	oos.writeObject(sphereTable);
	oos.close();
	fos.close();
	} catch (IOException ie) {System.err.println("SphereLog: Error writing out spherelog!"); }
    }
   
	public static void dump() {
	Iterator keys = sphereTable.keySet().iterator();
	while(keys.hasNext()) {
	String key = (String) keys.next();
	int stat[] = (int []) get(key);
	System.out.println("MAC: " + key + " connected " + stat[0] + " tried " + stat[1] + " rate " + ((float) stat[0]/(float) stat[1])*100 );	
	}
} 
    public static void main(String args[]) {
	SphereLog.dump();
    }
    
}

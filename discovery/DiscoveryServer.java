package panoply.discovery;


import panoply.network.*;

import java.io.*;
import java.net.*;
import java.util.*;
import java.beans.*;

/**
 * Discover server. Broadcasts a UDP packet with this spheres base
 * information.
 */
public class DiscoveryServer implements Runnable  {

    private static final int WAITTIME = 500;
    public int beaconvar = 0;
    private boolean _die = false;
    private static final int SRCPORT = 4999;
    private static final String BCAST = "131.179.188.255"; //
    private static final String DESTHOST = BCAST;
    private static final String iface = "eth0"; //pull this out of QED.properties
    private static Network localnet;
    private static InetAddress localadd;
    public static ByteArrayOutputStream baos;    
    public byte[] beaconbytes;

  //ServiceEntryList sel;;

    public DiscoveryServer(String beacon, InetAddress laddr) {
	byte []qedheader = (new String("QED")).getBytes();
	ByteArrayOutputStream baos = new ByteArrayOutputStream();
	localadd = laddr;
	try{
	baos.write(qedheader,0,qedheader.length);
	byte []networkdesc = beacon.getBytes();
	baos.write(networkdesc,0,networkdesc.length);
	baos.flush();
	baos.close();
	beaconbytes = baos.toByteArray();
	} catch (IOException ioe) {ioe.printStackTrace();}
    }

  /**
   * Part of the Runnable interface. This just starts the beacon.
   */
  public void run() {
    try {
	DatagramSocket ds = new DatagramSocket(SRCPORT,localadd);	
	
	while (!_die) {
	    
	    
	    ds.send(new DatagramPacket(beaconbytes,
				       beaconbytes.length,
				       InetAddress.getByName(DESTHOST),
				       SRCPORT));
	    Thread.sleep(WAITTIME);
	}
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }
  
  /**
   * For the controlling thread to tell this one to stop.
   */
  public void die() {
    _die = true;
  }


  /**
   * Run independent of higher layers
   */
  public static void main(String argc[]) {
      DiscoveryServer ds;
      try {
      NetworkInterface nic = NetworkInterface.getByName(iface);
      Enumeration addresses = nic.getInetAddresses();
      localadd = (InetAddress) addresses.nextElement();
      localnet = new Network(0,"QED-Boelter-3564",3);
      localnet.setManaged(false);
      localnet.setWEP(false);
      localnet.setGateway(localadd);
      ds = new DiscoveryServer(localnet.writeOut(),localadd);
      ds.run();
      } catch (SocketException se) {se.printStackTrace();}

  }

}




	/*
	// I DON"T THINK THIS IS NEEDED
	public void loadConfig() {
	try {
	BufferedReader buf = new BufferedReader(new FileReader("netinfo"));
	}
	catch (Exception e) {
	e.printStackTrace();
	System.out.println("Error opening service info file");
	return;
	}
	
	ServiceEntry se = null;
	sel = new ServiceEntryList();
	
	String line = buf.readLine();
	while (line != null) {
	if (!line.startWith("#")) {
	
	
	// do stuff
	
	
	}
line = buf.readLine();
}

}

private class ServiceEntryList extends LinkedList {
  public ServiceEntry findEntry(String e) {
  ListIterator li = listIterator(0);
while (li.hasNext()) {
  ServiceEntry se = (ServiceEntry)li.next();
if (se.getService().equals(e)) {
  return se;
}

}
return null;
}


}
*/




package panoply.discovery;
import java.util.*;

/**
 * Example code for how to use the discovery client
 *
 */
public class DiscoveryTest implements EventListener {

    /**
     * This _MUST_ be implemented by whatever wants to receive the
     * events from the DiscoveryClient.
     *
     * @param dm is the discovery message we receive
     */
    public void handleDiscoveryEvent(DiscoveryMessage dm)
	{
		try {
			Vector allSeenSpheres = dm.get();
			//
			// Update local info about what networks are available
			// currently.
			//
			for (int i = 0; i < allSeenSpheres.size(); i++) {
			    System.out.println("QEDClient available network: " + 
					       allSeenSpheres.elementAt(i));
			}
			//
			// Set which networks we are connected to... probably get this
			// from some local information somewhere
			//
			Vector v = new Vector();
			v.add("panapoly:MYUUIDGOESHERE"); // fake connection
			dm.set(v);
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}
    /* this is a dummy method so we can run DiscoveryTest stand alone */
    private void doStuff(String device) throws Exception {
	DiscoveryClient dc = new DiscoveryClient(device);
	
	// set the time between renotifications of non conencted networks
	// (it will normally default to 10 seconds... so you don't have to
	// set it if you want it to be 10 seconds
	dc.setSphereRenotification(10000); // 10 seconds
	
	// if we don't hear from a network after this long, remove it from
	// the list of networks we have seen
	dc.setSphereTimeout(600000); // 10 mins
	
	// make sure we get the messages
	dc.addDiscoveryListener(this);
	
	// start the thread
	Thread DCThread = new Thread(dc);
	DCThread.start();
	
	// now go do whatever... in this case, we just shoot the breeze
	DCThread.join();
    }




	public static void main(String argv[]) throws Exception {
		if (argv.length < 1) {
			System.out.println("usage: java qed.discovery.DiscoveryTest network_device");
			System.exit(1);
		}

		// have to do this, beacuse complains about static tag
		DiscoveryTest dt = new DiscoveryTest();
		dt.doStuff(argv[0]);
	}


}

package panoply.discovery;


import java.util.Vector;

/**
 * This is used buy the QED Client and the Discovery Client to pass
 * information between them. The Discovery Client tells the QED Client
 * about new networks with a message, and the QED Client tells the
 * Discovery Client which networks it is connected to.
 *
 */
public class DiscoveryMessage {

	private boolean available;
	private Vector sphereList;

	public DiscoveryMessage()
	{
		available = false;
	}

	public synchronized Vector get() 
	{
		while (available == false) {
			try	{
				wait();
			}
			catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		available = false;
		notifyAll();
		return sphereList;
	}

	public synchronized void set(Vector _s)
	{
		while (available == true) {
			try {
				wait();
			}
			catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		sphereList = _s;
		available = true;
		notifyAll();
	}
				
	
}



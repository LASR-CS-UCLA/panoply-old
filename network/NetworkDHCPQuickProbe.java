package panoply.network;

import java.net.*;
import java.io.*;
import java.util.Random;
import java.util.StringTokenizer; 
import edu.bucknell.net.JDHCP.*;

import panoply.sphere.*;

//----------------------------------------------------------------
// Network DHCP Probe: Joins a network, sends a DISCOVER packet
// and waits for an OFFER.
//----------------------------------------------------------------

public class NetworkDHCPQuickProbe extends Thread
{
    String Iface;
    String Hwaddr;
    String Essid[];
    String Mode[];
    int Channel[];
    int numNetworks;
    int tries;
    public SphereManager sphereMgr;

	static {
		try {
		System.loadLibrary("hwaddr");
		} catch (Exception e) {}
	}

	private native String getHwAddr(String iface);

	public NetworkDHCPQuickProbe(String iface, String essid[], String mode[], int channel[], int numNets, int tr, SphereManager sm)
	throws Exception
	{
		Iface = iface;
		Hwaddr = getHwAddr(iface);
		//System.out.println(Hwaddr);
		Essid = new String[numNets];
		Mode = new String[numNets];
		Channel = new int[numNets];
		Essid = essid;
		Mode = mode;
		Channel = channel;
		
		numNetworks = numNets;
		tries = tr;
		sphereMgr = sm;
	//System.out.println(iface+":"+essid[0] + ":"+mode[0]);
	}

	public void run()
	{
		try{
		Runtime rt = Runtime.getRuntime();
		(rt.exec("/sbin/iptables -t nat -F")).waitFor();
		(rt.exec("/sbin/iptables -t nat -A PREROUTING -j DNAT -p udp --sport " + Integer.toString(DHCPMessage.SERVER_PORT) + " --dport " + Integer.toString(DHCPMessage.CLIENT_PORT) + " --to-destination 255.255.255.255:"+Integer.toString(DHCPMessage.CLIENT_PORT))).waitFor();
		WirelessConfig wconf = new WirelessConfig(Iface);
		//wconf.setMonitor(false);
		for(int i=0; i<numNetworks; i++)
		{
			try{
			wconf.setESSID(Essid[i]);
			wconf.setMode((Mode[i].equals("ad-hoc") ? 1:0));
			wconf.setChannel(Channel[i]);
			//System.out.println(Iface+":"+Essid[i] + ":"+Mode[i]);
			DHCPSocket mySocket = new DHCPSocket(DHCPMessage.CLIENT_PORT);
        		QuickClient x = new QuickClient(mySocket, Hwaddr,tries,sphereMgr,Essid[i],Channel[i]);
			x.start();
			while(x.isAlive()) {}
			mySocket.close();
       			System.out.println(Essid[i]+":" +wconf.getStrength());
			
	 	} catch (java.net.BindException e1) {
			System.err.println("Socket Bind Error: ");
			System.err.print("Another process is bound to this port\n");
			System.err.print("or you do not have access to bind a process ");
			System.err.println("to this port");
    		} catch (Exception e) {}
		}
		//wconf.setMonitor(true);
		(rt.exec("/sbin/iptables -t nat -F")).waitFor();
		} catch (Exception e) {}
	}

}


//----------------------------------------------------------------
// Client class
//----------------------------------------------------------------


class QuickClient extends Thread {

    DHCPSocket bindSocket = null;
    byte hwaddr[] = new byte[16];
    InetAddress serverIP;
    int portNum;  
    // DHCP option constants
    static final int REQUESTED_IP = 50;
    static final int LEASE_TIME = 51;
    static final int MESSAGE_TYPE = 53;
    static final int T1_TIME = 58;
    static final int T2_TIME = 59;
    
    int MAX_TRIES = 10;
    String essid;
    int channel;
    
    SphereManager sphereMgr;
    //----------------------------------------------------------------
    // Constructor for Client class
    //----------------------------------------------------------------

    public QuickClient(DHCPSocket inSocket, String inHwaddr, int tries, SphereManager sm, String Essid, int Channel) {
    	MAX_TRIES = tries;
	bindSocket = inSocket;
	hwaddr = ChaddrToByte(inHwaddr); 
	this.setName(inHwaddr);   // set thread name 
	// note: a DHCPMessage can take no parameters and these values here
	// would still be the default. 
	serverIP = DHCPMessage.BROADCAST_ADDR;  // localnet broadcast
	portNum = DHCPMessage.SERVER_PORT; // default DHCP server port
	sphereMgr = sm;
	essid = Essid;
	channel = Channel;
    }
    
    //----------------------------------------------------------------
    // Thread main
    //----------------------------------------------------------------

    public void run ()
    {
	try{
	    DHCPMessage offerMessageIn = new DHCPMessage(serverIP, portNum);
	    offerMessageIn = SendDiscover();
	    
	} catch (Exception e) {}
    }

    // -------------------------------------------------------------------
    // dhcpclient message send/recieve functions
    // -------------------------------------------------------------------

    // Sends DHCP Discover Message and returns the recieved Offer Message

    private DHCPMessage SendDiscover () {
	Random ranXid = new Random();
	DHCPMessage messageIn = new DHCPMessage(serverIP, portNum);
	DHCPMessage messageOut = new DHCPMessage(serverIP, portNum);
	try {
	  // fill DHCPMessage object 
	    messageOut.setOp((byte) 1);    //setOp Method being used
	    messageOut.setHtype((byte) 1);
	    messageOut.setHlen((byte) 6);
	    messageOut.setHops((byte) 0);
	    messageOut.setXid(ranXid.nextInt()); // should be a random int
	    messageOut.setSecs((short) 0);
	    messageOut.setFlags((short) 0);
	    messageOut.setChaddr(hwaddr); // set globaly defined hwaddr

	    // Uncomment below to set host up as a bootp relay agent. Do this
	    // if you are trying to send messages containing hardware adresses
	    // other than your own. 
	    //InetAddress ia = InetAddress.getLocalHost();
            //byte[] ip = ia.getAddress();
            //messageOut.setGiaddr(ip);

	    byte[] opt = new byte[1];
	    opt[0] = (byte) DHCPMessage.DISCOVER;
	    
	    messageOut.setOption(MESSAGE_TYPE, opt);
	   
	    bindSocket.send(messageOut); // send DHCPDISCOVER
	    Thread.sleep(50);
	    bindSocket.send(messageOut); // send DHCPDISCOVER
	    Thread.sleep(50);
	    bindSocket.send(messageOut); // send DHCPDISCOVER
	    Thread.sleep(50);
	    bindSocket.send(messageOut); // send DHCPDISCOVER
	    Thread.sleep(50);
	    bindSocket.send(messageOut); // send DHCPDISCOVER
	    Thread.sleep(50);
	    bindSocket.send(messageOut); // send DHCPDISCOVER
	    Thread.sleep(50);
	    bindSocket.send(messageOut); // send DHCPDISCOVER
	    Thread.sleep(50);
	    bindSocket.send(messageOut); // send DHCPDISCOVER
	    Thread.sleep(50);
	    bindSocket.send(messageOut); // send DHCPDISCOVER
	    Thread.sleep(50);
	    bindSocket.send(messageOut); // send DHCPDISCOVER
	    Thread.sleep(50);




	    //bindSocket.receive(messageIn);
	    boolean sentinal = true;
	    int count = 0;
	    /*
    	    while (sentinal) {
		if(count > MAX_TRIES) {
		    byte[] op = new byte[1];
		    op[0] = (byte) 0;
		    messageIn.setOption(MESSAGE_TYPE, op);
		    break;
		}
		if (bindSocket.receive(messageIn)) {
		    if (messageOut.getXid() == messageIn.getXid())
			sentinal = false;
		    else
			bindSocket.send(messageOut); 
		}
		else
		    bindSocket.send(messageOut); 
		count++;
	    }*/
	} catch (SocketException e) {
            System.err.println(e);
        } catch (Exception e) {
            System.err.println("dhcpclient::SendDiscover:" + e);
        }  // end catch
    
	return messageIn;
	    
    }

    // ------------------------------------------------------------------
    // start dhcpclient Util functions
    // ------------------------------------------------------------------

    // Converts byte[4] => long

    long byteToLong (byte inB[]) {
	long ttime = (((char) inB[0] * (256*256*256)) + 
                      ((char) inB[1]*(256*256)) + 
                      ((char) inB[2]*(256)) + 
                      (char) inB[3]);
        return ttime;
    }
    
    // Converts byte[4] => Strings

    String bytesToString(byte inB[]) {
	String st = new String();
        for (int n = 0; n < 4; n++) {
            st += (int)((char) inB[n]%256);
            if (n < 3) {
                st += ".";
            }
        }
        return st;
    }
    
    // Converts the Chaddr String => byte[15]
    
    private byte[] ChaddrToByte(String inChaddr) {
	StringTokenizer token = new StringTokenizer(inChaddr, ":");
	Integer tempInt = new Integer(0);
	byte outHwaddr [] = new byte[16];
	int temp;
	int i = 0;                                                     
	while (i < 6) {
	    temp = tempInt.parseInt(token.nextToken(), 16); 
	    outHwaddr[i] = (byte) temp;
	    i++;
	}
	return outHwaddr;
    }
    
}

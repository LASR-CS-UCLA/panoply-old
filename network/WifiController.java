package panoply.network;

import java.io.*;
import java.net.*;



public class WifiController  {
    
    static String startcmd = "s";
    static String stopcmd  = "x";
    static String quitcmd  = "q";
    DatagramSocket listener;
    
    public WifiController() {
	try {
	listener = new DatagramSocket(4444,InetAddress.getByName("127.0.0.1"));
	} catch(Exception e) { e.printStackTrace();}
    } 
    
    
    public void start() {
	try {
	    DatagramSocket ds = new DatagramSocket();
	    DatagramPacket dp =
		new DatagramPacket(startcmd.getBytes(), 1, 
				   InetAddress.getByName("127.0.0.1"), 
				   10011);
	    ds.send(dp);
	    ds.close();
	} catch (Exception e) {e.printStackTrace();}
	(new WifiListener(listener)).start();
    }
    
    
    
    
    
    public static void main(String[] argv) throws Exception {
	/*	if (argv.length != 1) {
		System.out.println("usage: charsend char\n");
		System.exit(0);
		}
		
		DatagramSocket ds = new DatagramSocket();
		DatagramPacket dp =
		new DatagramPacket(argv[0].getBytes(), 1, 
		InetAddress.getByName("127.0.0.1"), 
		10011);
		ds.send(dp);
		ds.close();
	*/
	
	WifiController controller = new WifiController();
	controller.start();
    }
    
}

class WifiListener extends Thread {
    DatagramSocket ds = null;
    DatagramPacket packet = new DatagramPacket(new byte[1500],1500);
    WifiListener(DatagramSocket listener) {
	ds = listener;
	
    }
    public void run() {
	try {
	    ds.receive(packet);
	    System.out.println(packet.getData());
	} catch (Exception e) {e.printStackTrace();}
    
    }

}




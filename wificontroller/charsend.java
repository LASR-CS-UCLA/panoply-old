package qed.sphere;

import java.io.*;
import java.net.*;



public class charsend {
    
    

	public static void main(String[] argv) throws Exception {

		if (argv.length != 1) {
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
	}

}

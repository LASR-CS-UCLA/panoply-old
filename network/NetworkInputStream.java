package panoply.network;

import java.io.*;


public class NetworkInputStream extends PushbackInputStream {
    
    boolean innetwork = false;
    
    public NetworkInputStream(InputStream in) {
	super(in, 1500000);

    }

    
    public int read(byte []b, int off, int len) throws java.io.IOException {
	byte []c = new byte[len];
	int i;
	int retval = super.read(b,off,len);
	
	for(i=0;i<retval;i++) {
	    c[i] = b[i];
	    if(b[i]=='<' && innetwork == true){i--; innetwork=false;break;}
	    if(b[i]=='<' && innetwork == false) {innetwork = true; }
	    if(b[i]=='>') {
		System.out.println("Found a network boundary.");
		innetwork = false;
		break;
	    }
	}
	

	if( i < retval-1 ) { //found a network, pushback remainder
	    super.unread(b,i+1,retval-(i+1));
	    return i+1;
	}
	return retval;
    }

}

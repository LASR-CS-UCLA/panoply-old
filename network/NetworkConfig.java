package panoply.network;

import java.util.*;
import java.net.*;

import panoply.client.*;

public class NetworkConfig extends HashMap {
    
    public NetworkConfig() {
	String netconf = PanoplyClient.getProperty("NetworkConfig");
	StringTokenizer st = new StringTokenizer(netconf,";");
	while(st.hasMoreTokens()) {
	    String netpref = st.nextToken();
	    hashNetworkConfig(netpref);
	}
	
    }


    void hashNetworkConfig(String netpref) {
	StringTokenizer st = new StringTokenizer(netpref,",");
	
	String []netsym;
	Vector attribs = new Vector();
	//get the network ID for this entry
	if(st.hasMoreTokens()) netsym = parseNetSym(st.nextToken());
	else return; //empty entry
	while(st.hasMoreTokens()) {
	    attribs.add(st.nextToken());
	}
	for(int i = 0;i<netsym.length;i++) {
	    put(netsym[i],attribs);
	}
    }
    
    /** **************
     ** parseNetSym **
     *****************
     ** parseNetSym parses the network descriptor from the
     ** NetworkConfig preference in the Panoply.properties file. This
     ** can be easily extended to allow many to one mappings for
     ** network descriptions. Currently, we just assume a single ESSID
     ** identifier--this could be extended to MAC address, network ID,
     ** etc.
     **/
    
    String[] parseNetSym(String netdesc) {
	String []netsyms = new String[]{netdesc};
	return netsyms;
    }
    
    boolean hasEntry(Network net) {
	return containsKey(net.networkName());

    }
    
    String getExtraJoinArgs(Network net) {
	String netkey = net.networkName();
	String attr = null;
	String val = null;
	StringBuffer args = new StringBuffer();
	Vector attribv = (Vector) get(netkey);
	Enumeration attribs = attribv.elements();
	
	while(attribs.hasMoreElements()) {
	    attr = (String) attribs.nextElement();
	    if(!attribs.hasMoreElements()) {System.err.println("Error in properties file: NetworkConfig entry has illegal syntax."); break; }
	    val = (String) attribs.nextElement();
	    
	    if(attr.equals("wep")) { args.append(",w,"); args.append(val); }
	    else if(attr.equals("ip")) { args.append(",i,"); args.append(val); }
	    else if(attr.equals("gw")) { 
		args.append(",g,"); 
		args.append(val);
		try {
		    net.setGateway(InetAddress.getByName(val)); 
		} catch (UnknownHostException uhe){};
		}
	    else if(attr.equals("bc")) { args.append(",b,"); args.append(val); }
	    else if(attr.equals("nm")) { args.append(",n,"); args.append(val); }
	    

	}
	
	return new String(args);
    }

}

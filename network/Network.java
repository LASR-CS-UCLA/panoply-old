package panoply.network;

import java.io.*;
import java.lang.*;
import java.net.*;
import java.util.*;

import panoply.util.*;

public class Network implements Serializable {

    int networktype = 0; //0 indicates Panoply sphere, 1 indicates
			 //legacy 802.11
    int channel = 0;

    int port = 0;//port used to access Sphere

    String networkname = null;
    String networkdesc = null;
    boolean managed = false;
    boolean wep = false;
    boolean answersdhcp = false;
    long timeseen = 0;
    InetAddress gateway = null;
    byte []macaddr = new byte[] {0,0,0,0,0,0};
    Vector members = new Vector();

    public Network() {

    }

    public Network(int type, String name) {
	networktype=type;
	networkname=name;
	touch();
    }

    public Network(int type, String name, int chan) {
	networktype=type;
	networkname=name;
	channel=chan;
	touch();
    }

    public Network(int type, String name, int chan, byte []addr) {
	networktype=type;
	networkname=name;
	channel=chan;
	macaddr = addr;
	touch();
    }
    
    public void touch() {
	timeseen = (new Date()).getTime();
    }

    public long getTime() {
	return timeseen;
    }
   
    public InetAddress getGateway() {
	return gateway;
    }
    
    public boolean networkEquals(Object o) {
	Network n = (Network) o;
	if(n.gateway!=null && gateway!=null)
	    return gateway.equals(n.gateway);
	else if(n.networkname != null && n.networkname.equals(networkname)) return true;
	else return false;
    }

    public boolean equals(Object o) {
	Network n = (Network) o;
	if(n.networktype==networktype && 
	   n.port==port &&
	   n.channel==channel &&
	   n.networkname.equals(networkname) &&
	   n.managed == managed &&
	   //	   n.answersdhcp == answersdhcp &&
	   n.macaddr[0] == macaddr[0] && 
	   n.macaddr[1] == macaddr[1] && 
	   n.macaddr[2] == macaddr[2] && 
	   n.macaddr[3] == macaddr[3] && 
	   n.macaddr[4] == macaddr[4] && 
	   n.macaddr[5] == macaddr[5] && 
	   n.wep == wep) return true;
	
	return false;

    }
    
    public void setManaged(boolean ismanaged) {
    	managed=ismanaged;
	}

    public void setWEP(boolean haswep) {
    	wep=haswep;
	}
		
    public void setGateway(InetAddress gw) {
	gateway = gw;
    }
   
    public void setDHCP(boolean dhcp) {
	answersdhcp = dhcp;
    }  
  
    public boolean answersDHCP() {
	return answersdhcp;
    }

    public boolean hasMac(byte nmacaddr[]) {
	   if(nmacaddr[0] == macaddr[0] && 
	      nmacaddr[1] == macaddr[1] && 
	      nmacaddr[2] == macaddr[2] && 
	      nmacaddr[3] == macaddr[3] && 
	      nmacaddr[4] == macaddr[4] && 
	      nmacaddr[5] == macaddr[5]) 
	       return true;
	   else return false;
    }
    

    public int networkType() { 
		return networktype;
	} 
    public String networkName() { 
		return networkname;
	} 

	public int networkChannel() {
		return channel;
	}

	public String networkMode() {
		return managed == false ? "ad-hoc" : "Managed";
	}
    
    public String writeOut() {
	StringBuffer sb = new StringBuffer();
	sb.append("<network name=\""+networkname);
	sb.append("\" channel=\""+channel);
	sb.append("\" managed=\""+managed);
	sb.append("\" gw=\""+gateway.toString());
	sb.append("\" answersdhcp=\""+answersdhcp);
	sb.append("\">");
	
	sb.append("</network>");
	return new String(sb);
    }
    
    static public Network readIn(String netdesc) {
	NetworkParser np = new NetworkParser(netdesc);
	return np.parse();
    }
    
    public void setAttr(String attr, String value) {
	value = value.substring(1,value.length()-1);
	if(attr.equals("name")) networkname=value;
	
	if(attr.equals("channel")) channel=Integer.parseInt(value.trim());
	
	if(attr.equals("port")) port=Integer.parseInt(value.trim());
	
	if(attr.equals("managed")) managed=(value.equals("true") ? true : false);
	
	if(attr.equals("gw")) 
	    try {
		System.err.println("Setting gw to " + value);
		gateway=InetAddress.getByName(value);
		System.err.println(gateway);
	    } catch (UnknownHostException uhe) {uhe.printStackTrace();}

	if(attr.equals("managed")) answersdhcp=(value.equals("true") ? true : false);
    }
    

    
public String toString() {
    return (new String(networkname + " gw: " + gateway + " channel " + channel + " time " + timeseen ));
    }	
}

//NetworkParser.java

package panoply.network;

import java.io.*;
import java.util.*;
import java.net.*;


public class NetworkParser
{

    String input;                                        // input string
    boolean eof;                                         // end-of-file
    int position;                                        // current input posn
    int lastPosition;                                    // last character pos
    Network net = null;                                  //our network object

    
  /*
  ***************************************************************************
  ** NetworkParser **
  *******************
  */
  /**
   ** NetworkParser takes in a network description and generates a
   ** Network Object.
   ** @param input A String to be parsed.
  ***************************************************************************
  */
  public NetworkParser(String input)
  {
      this.input = input;                                   // remember input
  }

    /*
  ***************************************************************************
  ** ** parse **
  ** ***********
  */
  /**
  ** This method parses the preprocessed input and returns an object.
  ** If it fails to turn the string into canonical form, it will
  ** return an instance of ParseFailure
  ** 
  ** @return Query - hopefully the parsed query
  ** @exception BooleanParserException  Query has invalid syntax.
  ***************************************************************************
  */
    public Network parse() {
	Network network = new Network();

	boolean seennetwork = false;
	String token;
	StringTokenizer st = new StringTokenizer(input,"<>= \0\r\n", false);
	if(!input.startsWith("<")) return null;
	while(st.hasMoreTokens()) {
	    token = st.nextToken();
	    if(token.equals("network")) {
		if(seennetwork) return network;
		else {
		    seennetwork = true;
		    continue;
		}
	    }
	    
	    else  {
		if (seennetwork && st.hasMoreTokens()) { 
		    network.setAttr(token,getValue(st));
		}
		else { 
		    byte b[] = token.getBytes();
		    System.out.println("Unmatched token: "+token);
		    for(int i = 0; i<b.length; i++)
		    System.out.print(i + ":" + b[i] + ":");
		    System.out.print("\n");
		    network.touch();
		    return network;
		}
	    }
	    
		
       
	}
	return network;
    }

    String getValue(StringTokenizer st) {
	String value = null;
	String partial;
	boolean starts, ends;
	
	while(st.hasMoreTokens()) {
	    partial = st.nextToken();
	    starts = partial.startsWith("\"");
	    ends = partial.endsWith("\"");
	    if(starts && ends) return partial;
	    if(starts && value == null) { value = partial; continue;}
	    if(starts && value != null) return null; //throw unmatched quote 
	    if(ends && value !=null) { value = value + " " + partial; return value; }
	    if(ends && value ==null) return null; //throw unmatched quote
	    if(!ends && !starts) { value = value + " " + partial; continue; }
	
	    
	}

	return null;
    }

}


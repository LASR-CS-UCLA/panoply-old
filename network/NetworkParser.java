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
	StringTokenizer st = new StringTokenizer(input,"<>=/ \0", false);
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
		    network.setAttr(token,st.nextToken());
		    
		}
		else { 
		    byte b[] = token.getBytes();
		    //System.out.println("Unmatched token: ");
		    //for(int i = 0; i<b.length; i++)
		    //System.out.print(i + ":");
		    //System.out.print("\n");
		    return network;
		}
	    }
	    
		
       
	}
	return network;
    }

}


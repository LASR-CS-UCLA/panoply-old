/*
 * Copyright (c) 2001 The Regents of the University of California.
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in the
 *    documentation and/or other materials provided with the distribution.
 * 3. All advertising materials mentioning features or use of this software
 *    must display the following acknowledgement:
 *      This product includes software developed by the University of
 *      California, Los Angeles and its contributors.
 * 4. Neither the name of the University nor the names of its contributors
 *    may be used to endorse or promote products derived from this software
 *    without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE REGENTS AND CONTRIBUTORS ``AS IS'' AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED.  IN NO EVENT SHALL THE REGENTS OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS
 * OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION)
 * HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT
 * LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY
 * OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 */

package panoply.policy;

import java.util.*;

import panoply.network.*;
import panoply.discovery.*;
import panoply.client.*;
import panoply.sphere.*;

/**
 */

public class AutoJoinPreferred extends Policy {
    Vector preferred = new Vector(20);
    int min = -1;
    int net = -1;
    long window;
    long timeout; //timeout indicates after how long we should reset our state
    long begin = 0;
    boolean justjoined = false;
    public AutoJoinPreferred() {
	String prefvalue = PanoplyClient.getProperty("AutoJoinPreferredSpheres");
	window = PanoplyClient.getIntProperty("AutoJoinPreferredWindow",5000);
	timeout = PanoplyClient.getIntProperty("AutoJoinPreferredTimeout",10000);
	
	StringTokenizer st = new StringTokenizer(prefvalue,",",false);
	while(st.hasMoreTokens()) {
	    preferred.add(st.nextToken());
	}
    }
    
   /**
    */
    protected Policy getInstance() {
    return this;
    }
    
    public int discoveryEvent(Vector spheres) {
	long time = System.currentTimeMillis();
	if(spheres.size()<1) return -1;
	if(time - begin > timeout) {
	    min = -1;
	    begin = time;
	    System.out.println("begin time: " + begin + "\nspheres: ");
	    for(int i = 0; i< spheres.size(); i++) 
		System.out.println( (SphereHandle) (spheres.elementAt(i)));
	    justjoined = false;
	    return -1;
	}
	
	if(time - begin > window) {
	    min = -1;
	}
	for(int i = 0; i < spheres.size(); i++) 
	    for(int j = 0; j < preferred.size(); j++) {
		if( ((SphereHandle)(spheres.elementAt(i))).getNetwork().networkName().equals( (String) (preferred.elementAt(j)))) {
		if(min == -1) { min = j; net = i; }
		    else if(j < min) { min = j; net = i;}
		}
	    }
	if(((time - begin) > window) && min >-1 && !justjoined) {
	    System.out.println("Found preferred network : " + (String) (preferred.elementAt(min)) + "begin: " + begin + " time: " + time + " diff: " + (time-begin) ) ;

	    min = -1;
	    justjoined = true;
	    begin = 0;
	    return net;
	}
	return -1;
    }
}

package panoply.network;
import java.util.*;

public class PingPolicy {
    int interval = 500; //ping interval in ms
    int sleepinterval = 500;
    
    double lossratethreshold = .50;
    int timeoutmin = 2000;
    int timeoutthreshold = 2;
    
    long t1 = 0;
    long t2 = 0;
    long diff = 0;
    
    
    public boolean processPing(byte buf[], int bytesread) {
		t2 = (new Date()).getTime();
		diff = t2-t1;
		if(t1 != 0) {
		    if((diff) > timeoutmin && bytesread == 0)  {
			return false;
		    }
		}
		if(bytesread > 0 || t1==0)
		    t1 = t2;
		return true;
    }


//interval at which to ping
public int getInterval() {
	return interval;
	}

//how frequently to check for ping responses
public int getSleepInterval() {
	return sleepinterval;
	}


}

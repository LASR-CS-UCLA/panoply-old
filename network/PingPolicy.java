package panoply.network;

public class PingPolicy {
int interval = 500; //ping interval in ms
int sleepinterval = 500;

double lossratethreshold = .50;
int timeoutmin = 2000;
int timeoutthreshold = 2;

long t1 = 0;
long t2 = 0;
int bytesread = 0;
long diff = 0;


public PingPolicy() {
}

//public boolean processPing(


//interval at which to ping
public int getInterval() {
	return interval;
	}

//how frequently to check for ping responses
public int getSleepInterval() {
	return sleepinterval;
	}


}



/******************************************************
 * the pcap fluff
 ******************************************************/

#include <net/ethernet.h>
#include <netinet/ether.h>
#include <netinet/ip.h>
#include <netinet/in.h>

#include "wificontroller.h"
#include "socklib.h"

#define BUFSIZE 1024
#define LISTENERPORT 2011

/* pcap vars */
pcap_t *pcap_handle = NULL;
char pcap_filter_s[] = "";
int sockfd = 0;

static char localhost[] = "127.0.0.1";
struct sockaddr_in localaddr;


void printMac(unsigned char *, char *);

/**
 * This is the pcap control loop
 */

void *pcapStart() {
  pthread_t pcapLoopThread;
  if(sockfd == 0) {
    sockfd = socket_connect(localhost, LISTENERPORT, SOCK_STREAM);
  }
  
  


  for ( ; ; ) {
   
    //    printf("Waiting to start pcap\n");
 
    /* START */
    if (pthread_mutex_lock(&start_pcap_mutex) != 0) {
      printf("Error locking start pcap mutext\n");
      exit(1);
    }
    //    printf("now waiting for start\n");
    while (start_pcap == 0)
      pthread_cond_wait(&start_pcap_cond, &start_pcap_mutex);
    //    printf("Got pcap start... initializing pcaploop()\n");
    /* start the thread that does the pcap loop call */
    if (pthread_create(&pcapLoopThread, NULL, pcapDoLoop, NULL) != 0) {
      printf("error creating pcap thread \n");
    }
    start_pcap = 0;
    if (pthread_mutex_unlock(&start_pcap_mutex) != 0) {
      printf("Error unlocking start pcap mutext\n");
      exit(1);
    }

    /*    printf("Checking for pcap quit\n"); */

    /* QUIT TEST */
    /*
			if (pthread_mutex_lock(&quit_pcap_mutex) != 0) {
      printf("Error locking quit pcap mutext\n");
      exit(1);
			}
			if (quit_pcapture == 1) { 
      pthread_mutex_unlock(quit_pcap_mutex);
      pcap_close(pcap_handle);
      sleep(1);
      pthread_exit(NULL);
			}
			if (pthread_mutex_unlock(quit_pcap_mutex) != 0) {
      printf("Error unlocking quit pcap mutext\n");
      exit(1);
			}
    */

    printf("Waiting for pcap stop\n");
    
    /* STOP */
    if (pthread_mutex_lock(&stop_pcap_mutex) != 0) {
      printf("Error locking stop pcap mutext\n");
      exit(1);
    }
    while (stop_pcap == 0)
      pthread_cond_wait(&stop_pcap_cond, &stop_pcap_mutex);
    /* will this work? */
    printf("Got pcap stop! Attempting to stop!\n");
    pcap_close(pcap_handle);
    stop_pcap = 0;
    pthread_join(pcapLoopThread, NULL);
    printf("joined pcapLoopThread\n");
    if (pthread_mutex_unlock(&stop_pcap_mutex) != 0) {
      printf("Error unlocking stop pcap mutext\n");
      exit(1);
    }


    printf("Checking for pcap quit\n");

    /* QUIT TEST */
    if (pthread_mutex_lock(&quit_pcap_mutex) != 0) {
      printf("Error locking quit pcap mutext\n");
      exit(1);
    }
    if (quit_pcap == 1) { /* messy... will it work? */
      printf("Got pcap quit! Attempting to shutdown\n");
      pthread_mutex_unlock(&quit_pcap_mutex);
      pcap_close(pcap_handle);
      pthread_exit(NULL);
    }
    if (pthread_mutex_unlock(&quit_pcap_mutex) != 0) {
      printf("Error unlocking quit pcap mutext\n");
      exit(1);
    }


  }

}


void * pcapDoLoop() {

  char pcap_errbuf[PCAP_ERRBUF_SIZE]; /* device and error string */
  struct bpf_program pcap_filter;     /* The compiled filter expression */
  bpf_u_int32 mask;                   /* The netmask of our sniff device */
  bpf_u_int32 net;                    /* The IP of our sniffing device */

  /* get the netmask */
  if (pcap_lookupnet(dev, &net, &mask, pcap_errbuf) == -1) {
    printf("pcap error lookingup netmaks:\n %s\n", pcap_errbuf);
    exit(1);
  }

  /* open the pcap handler, dev, BUFSIZE, promisc, timout, errbuf */
  pcap_handle = pcap_open_live(dev, BUFSIZE, 1, 0, pcap_errbuf);
  if (pcap_handle == NULL) {
    printf("pcap error opening device:\n %s\n", pcap_errbuf);
    exit(1);
  }

  /* compile */
  if (pcap_compile(pcap_handle, &pcap_filter, pcap_filter_s, 0, net) == -1) {
    printf("pcap error compipling filter\n %s\n:", pcap_geterr(pcap_handle));
    exit(1);
  }
  
  /* set filter */
  if (pcap_setfilter(pcap_handle, &pcap_filter) == -1) {
    printf("pcap error setting filter\n %s\n:", pcap_geterr(pcap_handle));
    exit(1);
  }

  /* !!!!!LEFT OFF HERE!!!!! */
  pcap_loop(pcap_handle, -1, got_packet, NULL);
  pcap_close(pcap_handle);

  pthread_exit(NULL);

}



/* testing stuff... remove later */
int pcounter = 0;


void got_packet(unsigned char *args,
		const struct pcap_pkthdr *header,
		const unsigned char *packet) {


  struct ether_header *eh;
  struct ip *ih;
  char src[6];
  char dest[6];
  char *essid;
  char *networkdesc;
  int i = 0;
  int j = 0;
  int foundnd = 0;
  int id = 0;
  int length = 0;
  int frameMainType, frameSubType, frameType;
  int bytes = 0;

  
  eh = (struct ether_header*) (packet+60);
  ih = (struct ip*) (packet + sizeof(struct ether_header));
  //  printf("\n");
  pcounter++;
  // printf("Got packet %i\n", pcounter);
  //  printf("header src: %s\n",ether_ntoa(eh->ether_shost));
  /*
  for(i=0;i<BUFSIZE;i++) {
  if(i%16 == 0) printf("\n");
  printf("%2x ",*(packet+i));
  
  }
  printf("\n");
  */
  
  frameMainType = (packet[0] & 0x0c) >> 2;
  frameSubType = (packet[0] & 0xf0) >> 4;
  frameType = (frameMainType << 4) | frameSubType;
  if(frameType == 0x08) { //802.11 Managemnt Beacon
    bcopy(packet+4,src,6);
    bcopy(packet+10,dest,6);
    
    i = 36; //start searching for channel tag at 36
            //we have to jump over the ESSID and other variable sized
            //pieces of info
    while(i<BUFSIZE) {
      id = *(packet+i) & 0xff;
      length = *(packet + i + 1) & 0xff;
      
      if(id != 0x03) { i+=length+2; continue;} //0x03 is the tag for channel
      id = *(packet+i+2);
      break;
    }
    
    length = *(packet+37); //length of ESSID
    essid = malloc(length+1);

    bcopy(packet+38,essid,length);
    essid[length]='\0';
    //printf("Network: %s Channel: %d",essid,id);
    //printMac(dest,"Mac");
    //printf("\n");
    //fflush(stdout);
  }
  else if(frameType == 0x20) {//802.11 data frame
    for(i=0;i<BUFSIZE-2;i++) {
      if((packet[i] == 'Q') && (packet[i+1]=='E') && (packet[i+2]=='D')) {
	i +=3; //skip QED header
	for(j=i;j<BUFSIZE-4;j++) {
	  if((packet[j]=='<') && (packet[j+1]=='/') && (packet[j+2]=='n') && (packet[j+3]=='e')) {foundnd = 1;}
	  if(foundnd) {
	    networkdesc = malloc(j-i+3);
	    strncpy(networkdesc,(packet+i),j-i);
	    networkdesc[j-i+1] = '\n';
	    bytes = j-i+3;
	    //	    printf("Writing network beacon to Panoply client.\n");
	    fflush(stdout);
	    if(sockfd==0) {//attempt to reconnect
	      sockfd = socket_connect(localhost, LISTENERPORT, SOCK_STREAM);
	    }
	    //send the data, if there's an error, reset the outbound socket
	    if(write(sockfd,networkdesc,bytes)<=0) sockfd = 0;
	    break;
	    
	  }
	}
	
	break;
      }
    }
  }
  
  
  
}

void printMac(unsigned char *addr, char *name) {
  int i;
  printf(" %s: ",name);
  for(i = 0;i<6;i++)
    printf("%x:",addr[i]);

}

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

char pcap_filter_s[] = "";

extern int newsockfd;

int state = 0; // 0 = not running, 1 = running
static char localhost[] = "127.0.0.1";
struct sockaddr_in localaddr;
pthread_mutex_t pcap_mutex = PTHREAD_MUTEX_INITIALIZER;

char *getTaggedParam(char *, int, int);
void printMac(unsigned char *, char *);
void *pcapCleanup(void *);
/**
 * This is the pcap control loop
 */

void *pcapStart() {

  pthread_t pcapLoopThread;
  


  for ( ; ; ) {
   
    //    printf("Waiting to start pcap\n");
 
    /* START */
    if (pthread_mutex_lock(&cmd_pcap_mutex) != 0) {
      printf("Error locking start pcap mutext\n");
      exit(1);
    }
    //    printf("now waiting for start\n");
    while (start_pcap == 0 && stop_pcap ==0 && quit_pcap == 0)
      pthread_cond_wait(&cmd_pcap_cond, &cmd_pcap_mutex);
    
    //printf("Got a command: %d %d\n",start_pcap, state);
    
    if(start_pcap == 1 && state == 0) {
      //printf("Starting pcap loop.\n");
      if (pthread_create(&pcapLoopThread, NULL, pcapDoLoop, NULL) != 0) {
	printf("error creating pcap thread \n");
      }
      start_pcap = 0;
      state = 1;
    }
    
    else if(stop_pcap == 1 && state == 1) {
      //printf("Got pcap stop! Attempting to stop!\n");

      //pcap_close(pcap_handle);

      stop_pcap = 0;
      state = 0;      
      pthread_cancel(pcapLoopThread);
      //      pthread_join(pcapLoopThread, NULL);
      //printf("canceled pcapLoopThread\n");
      stopped_pcap = 1;
    }

    else if (quit_pcap == 1) { /* messy... will it work? */
      //      printf("Got pcap quit! Attempting to shutdown\n");
      pthread_mutex_unlock(&cmd_pcap_mutex);
      quit_pcap = 0;

      //pcap_close(pcap_handle);

      pthread_exit(NULL);
    }

    else printf("start %d stop %d quit %d state %d\n",start_pcap,stop_pcap,quit_pcap,state);
    if (pthread_mutex_unlock(&cmd_pcap_mutex) != 0) {
      printf("Error unlocking command pcap mutext\n");
      exit(1);
    }

  }

}


void *pcapCleanup(void *handle) {
  pcap_close((pcap_t *) handle);
  pthread_mutex_unlock(&pcap_mutex);

}

void * pcapDoLoop() {

  char pcap_errbuf[PCAP_ERRBUF_SIZE]; /* device and error string */
  char cmd[200];
  pcap_t *pcap_handle = NULL;
  struct bpf_program pcap_filter;     /* The compiled filter expression */
  bpf_u_int32 mask;                   /* The netmask of our sniff device */
  bpf_u_int32 net;                    /* The IP of our sniffing device */
  
  //printf("pcap do loop beginning\n");
  

  pthread_mutex_lock(&pcap_mutex);

  
  sprintf(cmd,"/sbin/ifconfig %s 0.0.0.0 up",dev);
  system(cmd);
  usleep(1000);


  sprintf(cmd,"/sbin/ifconfig %s 192.168.150.150 up",dev);
  system(cmd);
  usleep(1000);

  /* get the netmask */
  if (pcap_lookupnet(dev, &net, &mask, pcap_errbuf) == -1) {
    printf("pcap error lookingup netmask:\n %s\n", pcap_errbuf);
    exit(1);
  }

  //printf("pcapDoLoop: got netmask\n");

  /* open the pcap handler, dev, BUFSIZE, promisc, timout, errbuf */
  
  //printf("pcapDoLoop: attempting to open device %s\n",dev);
  
  pcap_handle = pcap_open_live(dev, BUFSIZE, 1, 0, pcap_errbuf);
  pthread_cleanup_push(pcapCleanup,(void *) pcap_handle);
  
  if (pcap_handle == NULL) {
    printf("pcap error opening device:\n %s\n", pcap_errbuf);
    exit(1);
  }
  
  
  //printf("pcapDoLoop: opened pcap handler\n");
  /* compile */
  if (pcap_compile(pcap_handle, &pcap_filter, pcap_filter_s, 0, net) == -1) {
    printf("pcap error compipling filter\n %s\n:", pcap_geterr(pcap_handle));
    exit(1);
  }
  
  //printf("pcapDoLoop: compiled pcap rule\n");
  /* set filter */

  if (pcap_setfilter(pcap_handle, &pcap_filter) == -1) {
    printf("pcap error setting filter\n %s\n:", pcap_geterr(pcap_handle));
    exit(1);
  }

  //printf("pcapDoLoop: set pcap filter, calling pcap_loop\n");

  pcap_loop(pcap_handle,-1, got_packet, NULL);

  //printf("pcapDoLoop: closing handle\n");
    
  pcap_close(pcap_handle);
  pthread_mutex_unlock(&pcap_mutex);

  pthread_exit(NULL); 
}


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
  if(frameType == 0x08) { //802.11 Management Beacon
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
    networkdesc = malloc(200);
    bytes = sprintf(networkdesc,"<network mac=\"%s\" name=\"%s\" channel=\"%d\" managed=\"false\">",ether_ntoa(dest),essid,id);
    if(newsockfd !=0 && clear_to_send == 1) write(newsockfd,networkdesc,bytes);
    free(networkdesc);
    free(essid);
  }
  else if(frameType == 0x20) {//802.11 data frame
    for(i=0;i<BUFSIZE-2;i++) {

      if((packet[i] == 'Q') && (packet[i+1]=='E') && (packet[i+2]=='D')) {
	i +=3; //skip QED header
	for(j=i;j<BUFSIZE-2;j++) {
	  if((packet[j]=='"') && (packet[j+1]=='>')) {foundnd = 1; j+=2;}
	  if(foundnd) {
	    
	    networkdesc = malloc(j-i+3);
	    strncpy(networkdesc,(packet+i),j-i);
	    networkdesc[j-i+1] = '\n';
	    fflush(stdout);
	    bytes = j-i+3;
	    //send the data, if there's an error, reset the outbound socket
	    if(newsockfd !=0 && clear_to_send == 1) { 
	      write(newsockfd,networkdesc,bytes);
	      
	      //printf("Sent QED network desc.\n");
	    }
	    
	    free(networkdesc);
	    break;
	    
	  } //we found a full beacon (if)
	} //find end of QED beacon  (for)
	
	break; //break through outer for loop
      } //is QED packet (if)
    } // walk through packet (for)
  } //data frame
}

char *getTaggedParam(char *frame, int offset, int param) {  
  int id, length;
  char *retval;

  while(offset+1<BUFSIZE) {
    id = frame[offset] & 0xff;
    length = frame[offset+1] & 0xff;
    if(id != param) {offset+=length+2; continue;}
    retval = malloc((sizeof(char) * length)+1);
    bcopy(frame+offset+2, retval, length);
    retval[length+1] = '\0';
    return retval;
  }
  
} 


void printMac(unsigned char *addr, char *name) {
  int i;
  printf(" %s: ",name);
  for(i = 0;i<6;i++)
    printf("%x:",addr[i]);

}



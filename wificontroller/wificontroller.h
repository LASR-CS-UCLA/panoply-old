
#ifndef __WIFI_CONTROLLER_H__
#define __WIFI_CONTROLLER_H__

#include <stdio.h>
#include <stdlib.h>
#include <strings.h>
#include <string.h>
#include <unistd.h>

/* network stuff */
#include <sys/types.h>
#include <sys/socket.h>
#include <arpa/inet.h>
#include <netinet/in.h>
#include <pthread.h>

/* pcap stuff */
#include <pcap.h>

/* thread handles */
pthread_t mainThread;
pthread_t commandThread;
pthread_t pcapThread;
pthread_t streamerThread;
pthread_t hopperThread;


/* command stuff */
void *commandStart();
void commandLoop(int sockfd); 

extern char* dev;

extern int start_pcap; 
extern pthread_mutex_t start_pcap_mutex;
extern pthread_cond_t start_pcap_cond;

extern int stop_pcap;
extern pthread_mutex_t stop_pcap_mutex;
extern pthread_cond_t stop_pcap_cond;

extern int quit_pcap;
extern pthread_mutex_t quit_pcap_mutex;


/* pcap stuff */
void *pcapStart();
void *pcapDoLoop();
void got_packet(unsigned char *args,
								const struct pcap_pkthdr *header,
								const unsigned char *packet);



/* hopper stuff */ /* MAKE MORE EFFICIENT!!! */
void *hop();
void changeChannel(int);
int setChannel(unsigned char channel);
int cardType;
#ifndef SIOCIWFIRSTPRIV
#define SIOCIWFIRSTPRIV SIOCDEVPRIVATE
#endif

extern int stop_hop;
extern pthread_mutex_t stop_hop_mutex;
extern pthread_cond_t stop_hop_cond;


#endif // WIFI_CONTROLLER_H

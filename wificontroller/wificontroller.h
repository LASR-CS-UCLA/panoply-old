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
pthread_t pingThread;
pthread_t dhcpThread;

/* command stuff */
void *commandStart();
void commandLoop(int sockfd); 


extern char* dev;

extern int start_pcap; 
extern int stop_pcap;
extern int stopped_pcap;
extern int quit_pcap;
extern int clear_to_send;

extern pthread_mutex_t cmd_pcap_mutex;
extern pthread_cond_t  cmd_pcap_cond;

extern pthread_mutex_t hop_mutex;
extern pthread_mutex_t pcap_mutex;
extern pthread_mutex_t ping_mutex;
extern pthread_mutex_t dhcp_mutex;
/* pcap stuff */
void *pcapStart();
void *pcapDoLoop();
void got_packet(unsigned char *args,
								const struct pcap_pkthdr *header,
								const unsigned char *packet);

/* ping liveness detection */
void *pingAnalysis (void *);
void checkAndStopPing();

/* run command method */
void *runCommand(void *);
void *cmdCleanup(void *);

/* hopper stuff */ /* MAKE MORE EFFICIENT!!! */
void *hop();
void changeChannel(int);
int setChannel(unsigned char channel);
int cardType;
#ifndef SIOCIWFIRSTPRIV
#define SIOCIWFIRSTPRIV SIOCDEVPRIVATE
#endif

extern int stop_hop;
extern int stopped_hop;
extern pthread_mutex_t stop_hop_mutex;
extern pthread_cond_t stop_hop_cond;


#endif // WIFI_CONTROLLER_H

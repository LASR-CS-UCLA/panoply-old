


/******************************************************
 * the command fluff
 ******************************************************/

#include "wificontroller.h"

/**
 * Sets up the listening UDP port to accept the commands and starts
 * the command loop.
 */


int commandPort = 10011;
char localhost[] = "127.0.0.1";

/* for pcap control */
int start_pcap = 0; 
pthread_mutex_t start_pcap_mutex = PTHREAD_MUTEX_INITIALIZER;
pthread_cond_t start_pcap_cond = PTHREAD_COND_INITIALIZER;

int stop_pcap = 0;
pthread_mutex_t stop_pcap_mutex = PTHREAD_MUTEX_INITIALIZER;
pthread_cond_t stop_pcap_cond = PTHREAD_COND_INITIALIZER;

int quit_pcap = 0;
pthread_mutex_t quit_pcap_mutex = PTHREAD_MUTEX_INITIALIZER;


/* for hopper control */
int stop_hop = 0;
pthread_mutex_t stop_hop_mutex = PTHREAD_MUTEX_INITIALIZER;
pthread_cond_t stop_hop_cond = PTHREAD_COND_INITIALIZER;





void *commandStart() {
  
  int sockfd;
  struct sockaddr_in commandServer;
  
  /* open the socket */
  sockfd = socket(AF_INET, SOCK_DGRAM, 0);
  if (sockfd == -1) {
    printf("Error openning command listen socket\n");
    pthread_exit(NULL);
  }
  
  /* setup the data */
  memset(&commandServer, sizeof(commandServer),0);
  commandServer.sin_family = AF_INET;
  commandServer.sin_port = htons(commandPort);
  inet_aton(localhost, &commandServer.sin_addr);

  /* bind to the port */
  if (bind(sockfd, (struct sockaddr *) &commandServer, sizeof(commandServer)) != 0) {
    printf("Error binding to socket!\n");
    pthread_exit(NULL);
  }
  
  /* start the loop! */
  commandLoop(sockfd);

	return NULL;

}


/**
 * The loop where the commands are interpreted and run
 */
void commandLoop(int sockfd) { 

  int n;
  char command[1];
  struct sockaddr panoplyClient;
  socklen_t pcSize;
  struct in_addr localH;
  inet_aton(localhost, &localH);


  bzero(&panoplyClient, sizeof(panoplyClient));

  printf("-- Command listener started and listening!\n");
  
  for ( ; ; ) {
    
    /* get the command */
    n = recvfrom(sockfd, command, 1, 0, &panoplyClient, &pcSize);
	
    
    printf("-- Got command %c --\n", command[0]);
    
    /* do some error checking */
    if (((struct sockaddr_in *) &panoplyClient)->sin_addr.s_addr != localH.s_addr) {
      printf("Command not from localhost... ignoring!\n");
      continue;
    }
    
    if (n == -1) {
      printf("Error reciving from socket!\n");
      continue;
    }
    
    if (n == 0) {
      printf("No data recieved from socket!\n");
      continue;
    }
    /* interpret the command */
    switch(command[0]) {
    case 's':
      printf("Got start command\n");

      if (pthread_create(&hopperThread, NULL, hop, NULL) != 0) {
        printf("Error creating hopper thread\n");
      }

      if (pthread_mutex_lock(&start_pcap_mutex) != 0) {
        printf("Error locking start pcap mutext\n");
        exit(1);
      }   
      start_pcap = 1;
      if (pthread_cond_signal(&start_pcap_cond) != 0) {
        printf("Error signaling start cond\n");
        exit(1);
      }
      if (pthread_mutex_unlock(&start_pcap_mutex) != 0) {
        printf("Error unlocking start pcap mutext\n");
        exit(1);
      }   


      break;
    case 'x':
      printf("Got Stop command\n");

      if (pthread_mutex_lock(&stop_hop_mutex) != 0) {
        printf("Error locking on stophop\n");
        exit(1);
      }
      stop_hop = 1;
      pthread_cond_signal(&stop_hop_cond);
      if (pthread_mutex_unlock(&stop_hop_mutex) != 0) {
        printf("Error unlocking on stophop\n");
        exit(1);
      }   

      if (pthread_mutex_lock(&stop_pcap_mutex) != 0) {
        printf("Error locking stop pcap mutext\n");
        exit(1);
      }
      stop_pcap = 1;
      if (pthread_cond_signal(&stop_pcap_cond) != 0) {
        printf("Error signaling stop cond\n");
        exit(1);
      }
      if (pthread_mutex_unlock(&stop_pcap_mutex) != 0) {
        printf("Error unlocking stop pcap mutext\n");
        exit(1);
      } 

      break;
    case 'q':
      printf("Got command q... quiting\n");

      if (pthread_mutex_lock(&stop_hop_mutex) != 0) {
        printf("Error locking on stophop\n");
        exit(1);
      }
      stop_hop = 1;
      pthread_cond_signal(&stop_hop_cond);
      if (pthread_mutex_unlock(&stop_hop_mutex) != 0) {
        printf("Error unlocking on stophop\n");
        exit(1);
      }   

      printf("Setting stop first\n");
      if (pthread_mutex_lock(&stop_pcap_mutex) != 0) {
        printf("Error locking stop pcap mutext\n");
        exit(1);
      }
      stop_pcap = 1;

      printf("Now quiting\n");
      if (pthread_mutex_lock(&quit_pcap_mutex) != 0) {
        printf("Error locking quit pcap mutext\n");
        exit(1);
      }
      quit_pcap = 1;

      if (pthread_cond_signal(&stop_pcap_cond) != 0) {
        printf("Error signaling stop cond\n");
        exit(1);
      }
      if (pthread_mutex_unlock(&stop_pcap_mutex) != 0) {
        printf("Error unlocking stop pcap mutext\n");
        exit(1);
      } 
      if (pthread_mutex_unlock(&quit_pcap_mutex) != 0) {
        printf("Error unlocking quit pcap mutext\n");
        exit(1);
      }

      pthread_exit(NULL);     
      break;
    default:
      printf("Error... invalud command specified\n");
    }

  }
  
  
  
}




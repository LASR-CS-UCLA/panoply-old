

#include "wificontroller.h"


/**
 * Start up all the processes.
 */

/* needed beacuse used in other files */
char* dev = "";


int main(int argc, char **argv) {


  if (argc != 3){
    printf("Usage: wificontroller listeningdevice cardtype (Prism=0,Orinoco=1,Other=2)\n");
    exit(1);
  }
  
  mainThread = pthread_self();

  /* determine the sniffing device */
  dev = (char *) malloc( sizeof(char) * strlen(argv[1]) + 1);
  strcpy(dev, argv[1]);
  cardType = atoi(argv[2]);
  
  printf("Device selected for sniffing: %s\n", dev);
  printf("Type = %s\n",cardType == 0 ? "Prism" : (cardType == 1 ? "Orinoco" : "Other")); 
  /* start the command listener */
  if (pthread_create(&commandThread, NULL, commandStart, NULL) != 0) {
    printf("error creating command thread\n");
  }

  /* start the pcap fluff */
  if (pthread_create(&pcapThread, NULL, pcapStart, NULL) != 0) {
    printf("error creating pcap thread \n");
  }


  /* wait for the command stuff to finish */
  pthread_join(commandThread, NULL);
  pthread_join(pcapThread, NULL);
  
  return 0;
}





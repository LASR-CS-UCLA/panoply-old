

/******************************************************
 * the command fluff
 ******************************************************/

#include "wificontroller.h"
#include <linux/wireless.h>
#include <sys/ioctl.h>
/**
 * Sets up the listening UDP port to accept the commands and starts
 * the command loop.
 */


int commandPort = 10011;
int newsockfd = 0;
char localhost[] = "127.0.0.1";

void configureCard(char *device, char *args);

/* for pcap control */
int start_pcap = 0; 
int stop_pcap = 0;
int stopped_pcap = 0;
int quit_pcap = 0;
int clear_to_send = 0;

pthread_mutex_t cmd_pcap_mutex = PTHREAD_MUTEX_INITIALIZER;
pthread_cond_t  cmd_pcap_cond  = PTHREAD_COND_INITIALIZER;

/* for hopper control */
int stop_hop = 0;
int stopped_hop = 0;
pthread_mutex_t stop_hop_mutex = PTHREAD_MUTEX_INITIALIZER;
pthread_cond_t stop_hop_cond = PTHREAD_COND_INITIALIZER;

pthread_mutex_t hop_mutex = PTHREAD_MUTEX_INITIALIZER;

pthread_mutex_t dhcp_mutex = PTHREAD_MUTEX_INITIALIZER;


void *commandStart() {
  
  int sockfd;
  struct sockaddr_in commandServer;

  /* open the socket */
  sockfd = socket_declare(commandPort,SOCK_STREAM);
  if (sockfd == -1) {
    printf("Error opening command listen socket\n");
    pthread_exit(NULL);
  }
  

  commandLoop(sockfd);
  return NULL;

}


/**
 * The loop where the commands are interpreted and run
 */

void commandLoop(int sockfd) { 

  int n,i;

  char ipaddr[15];
  char cmd[1024];
  char args[1024];
  char *command;
  char *commandcopy;
  struct sockaddr panoplyClient;

  struct sockaddr_in cliadr;
  int clilen = sizeof(cliadr);

  socklen_t pcSize;

  struct in_addr localH;

  command = calloc(sizeof(char),1024);
  inet_aton(localhost, &localH);


  bzero(&panoplyClient, sizeof(panoplyClient));

  //  printf("-- Command listener started and listening!\n");
  
  newsockfd = accept(sockfd, (struct sockaddr *) &cliadr, &clilen);

  if(newsockfd == -1) printf("Error accepting incoming connection.\n");
  //  else printf("Got incoming connection.\n");
  for ( ; ; ) {
    memset(command,0,1024);
    /* get the command */
    n = read(newsockfd, command, 1024);
    if(n==0) exit(1);
    //    printf("-- Read command %s of length %d\n", command,n);
    
    /* do some error checking */
    if (((struct sockaddr_in *) &cliadr)->sin_addr.s_addr != localH.s_addr) {
	printf("Command not from localhost... ignoring!\n");
	
	printf("Command from %s\n",inet_ntoa(cliadr.sin_addr));
	continue;
    }
    
    if (n == -1) {
      //printf("Error receiving from socket!\n");
      continue;
    }
    
    if (n == 0) {
      //  printf("No data received from socket!\n");
      continue;
    }
      /* interpret the command */
      switch(command[0]) {

      case 'c': //cancel ping
	checkAndStopPing();
	break;
      
      case 'i': //initialize

      memset(cmd,0,1024);
      sprintf(cmd,"/usr/bin/killall dhclient"); 
      system(cmd);

      //printf("Got start command\n");
      stopped_hop = stopped_pcap = 0;
      
      if (pthread_create(&hopperThread, NULL, hop, NULL) != 0) {
        printf("Error creating hopper thread\n");
      }

      usleep(5000);
      if (pthread_mutex_lock(&cmd_pcap_mutex) != 0) {
        printf("Error locking command pcap mutext\n");
        exit(1);
      }   
      start_pcap = 1;
      if (pthread_cond_signal(&cmd_pcap_cond) != 0) {
        printf("Error signaling command cond\n");
        exit(1);
      }
      if (pthread_mutex_unlock(&cmd_pcap_mutex) != 0) {
        printf("Error unlocking start command mutext\n");
        exit(1);
      }   


      //stop

	sleep(2);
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

      if (pthread_mutex_lock(&cmd_pcap_mutex) != 0) {
        printf("Error locking command pcap mutext\n");
        exit(1);
      }
      stop_pcap = 1;
      if (pthread_cond_signal(&cmd_pcap_cond) != 0) {
        printf("Error signaling command cond\n");
        exit(1);
      }
      if (pthread_mutex_unlock(&cmd_pcap_mutex) != 0) {
        printf("Error unlocking command pcap mutext\n");
        exit(1);
      } 


      sleep(2);

      //start again

      stopped_hop = stopped_pcap = 0;
      
      if (pthread_create(&hopperThread, NULL, hop, NULL) != 0) {
        printf("Error creating hopper thread\n");
      }

      usleep(20000);
      if (pthread_mutex_lock(&cmd_pcap_mutex) != 0) {
        printf("Error locking command pcap mutext\n");
        exit(1);
      }   
      start_pcap = 1;
      if (pthread_cond_signal(&cmd_pcap_cond) != 0) {
        printf("Error signaling command cond\n");
        exit(1);
      }
      if (pthread_mutex_unlock(&cmd_pcap_mutex) != 0) {
        printf("Error unlocking start command mutext\n");
        exit(1);
      }   

      clear_to_send = 1;

      break;
	

      case 's':
	checkAndStopPing();
	memset(cmd,0,1024);
	if(dhcpThread != 0) {
	  pthread_cancel(dhcpThread);
	  pthread_join(dhcpThread,NULL);
	  dhcpThread = 0;
	}
	
	//printf("Got start command\n");
	stopped_hop = stopped_pcap = 0;
	
	if (pthread_create(&hopperThread, NULL, hop, NULL) != 0) {
	  printf("Error creating hopper thread\n");
	}
	
	if (pthread_mutex_lock(&cmd_pcap_mutex) != 0) {
	  printf("Error locking command pcap mutext\n");
	  exit(1);
	}   
	start_pcap = 1;
	if (pthread_cond_signal(&cmd_pcap_cond) != 0) {
	  printf("Error signaling command cond\n");
	  exit(1);
	}
	if (pthread_mutex_unlock(&cmd_pcap_mutex) != 0) {
	  printf("Error unlocking start command mutext\n");
	  exit(1);
	}   
	
	
	break;
    case 'x':
      //printf("Got Stop command\n");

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

	if (pthread_mutex_lock(&cmd_pcap_mutex) != 0) {
	  printf("Error locking command pcap mutext\n");
	  exit(1);
	}
	stop_pcap = 1;
	if (pthread_cond_signal(&cmd_pcap_cond) != 0) {
	  printf("Error signaling command cond\n");
	  exit(1);
	}
	if (pthread_mutex_unlock(&cmd_pcap_mutex) != 0) {
	  printf("Error unlocking command pcap mutext\n");
	  exit(1);
	} 
	


      //pthread_join(pcapThread, NULL);

      break;
      
      case 'j'://join a network
	//lock the stop mutex
	checkAndStopPing();
	if(dhcpThread != 0) {
	pthread_cancel(dhcpThread);
	pthread_join(dhcpThread,NULL);
	dhcpThread = 0;
	}

	if(!stopped_hop) {
	  if (pthread_mutex_lock(&stop_hop_mutex) != 0) {
	    printf("Error locking on stophop\n");
	    exit(1);
	  }
	  stop_hop = 1;
	  //stop hopping
	  pthread_cond_signal(&stop_hop_cond);
	  if (pthread_mutex_unlock(&stop_hop_mutex) != 0) {
	    printf("Error unlocking on stophop\n");
	    exit(1);
	  }   
	}
	
	if(!stopped_pcap) {
	  if (pthread_mutex_lock(&cmd_pcap_mutex) != 0) {
	    printf("Error locking command pcap mutext\n");
	    exit(1);
	  }
	  stop_pcap = 1;
	  //stop packet 
	  if (pthread_cond_signal(&cmd_pcap_cond) != 0) {
	    printf("Error signaling command cond\n");
	    exit(1);
	  }
	  if (pthread_mutex_unlock(&cmd_pcap_mutex) != 0) {
	    printf("Error unlocking command pcap mutext\n");
	    exit(1);
	  }
	  
	}
      for(i=1;i<1024;i++) {
	if(command[i] == '|') break;
      }
      
      if(i==1024) break;
      

      while(!stopped_hop && !stopped_pcap) pthread_yield();
      //sleep(2);
      
      /*
      memset(cmd,0,1024);
      sprintf(cmd,"/sbin/iwconfig %s %s",dev,args); 
      system(cmd);
      */
      
      configureCard(dev,command);
      break;
      
      case 'p': //liveness testing via inline ping
	checkAndStopPing();
	for(i=1;i<1024;i++) {
	  if(command[i] == '|') break;
	}
	
	if(i==1024) break;
	commandcopy = calloc(sizeof(char),i+2);
	strncpy(commandcopy,command,i+1);
	commandcopy[i+1] = '\0';
	if(pthread_create(&pingThread, NULL, pingAnalysis, (void *) commandcopy));
	
	
	break;


      case 'q':
	//printf("Got command q... quiting\n");
      checkAndStopPing();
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

      //printf("Now quitting\n");
      if (pthread_mutex_lock(&cmd_pcap_mutex) != 0) {
        printf("Error locking command pcap mutext\n");
        exit(1);
      }
      quit_pcap = 1;

      if (pthread_cond_signal(&cmd_pcap_cond) != 0) {
        printf("Error signaling cmd cond\n");
        exit(1);
      }
      if (pthread_mutex_unlock(&cmd_pcap_mutex) != 0) {
        printf("Error unlocking command pcap mutext\n");
        exit(1);
      } 
      if (pthread_mutex_unlock(&cmd_pcap_mutex) != 0) {
        printf("Error unlocking command pcap mutext\n");
        exit(1);
      }
      
      
      
      pthread_exit(NULL);     
      break;
    default:
      printf("Error... invalid command specified\n");
      }

  }
  
  
  
}

void configureCard(char *device, char *args) {
  int result = 0;
  static int fd = -1;
  struct iwreq ireq;
  struct ifreq ifr;
  struct sockaddr_in* addr=NULL;
  struct sockaddr* addrp=NULL;

  int *ptr;
  int i,j,k=0;
  char *essid;
  char *wepkey;
  char *hexkeybyte;
  char *ip;
  char *gw;
  char *bc;
  char *nm;
  char *cmd;
  int channel;
  int mode;
  int length;
  int setessid = 0;
  int setwepkey = 0;
  int setchannel = 0;
  int setmode = 0;
  int setip = 0;
  int setbc = 0;
  int setnm = 0;
  int setgw = 0;


  
  if(fd == -1) {
    fd = socket(AF_INET, SOCK_STREAM, 0);
    if (fd == -1)
      return;
  }
  //copy the interface name into the proper ireq entry for the ioctl call
  strcpy(ireq.ifr_ifrn.ifrn_name, device);
  

  //Parse each arguments
  for(i=1;i<1024;i++) { //get attribute
    switch (args[i]) {
      
    case '|': //end of the command
      i=1024; 
      break;
      
    case 'e':  //got an ESSID
      i+=2; //jump past the comma
      for(j=i;j<1024;j++) {
	if(args[j]==',') {j--; break;} //find the end of the essid
      }
      length = (j-i)+1; //j points at the last character
      //printf("Found essid of length %d.\n",length);
      essid = malloc(sizeof(char)*(length+1));
      strncpy(essid,args+i,length);
      essid[length] = '\0';
      //printf("essid: %s\n",essid);
      setessid = 1; //we set the essid
      
      i = j+1; //move pointer to comma 
      break; 

    case 'w': //WEP key
      i+=2;
      for(j=i;j<1024;j++) {
	if(args[j]==',') {j--; break;}
      }
      
      length = (j-i)+1; //set length of wepkey
      //printf("Found wepkey of length %d (%d bits).\n",length,((length)/2)*8);
      //printf("...assuming hex\n");

      wepkey = malloc(sizeof(char)*(length+2)/2); //allocate memory for key
      hexkeybyte = malloc(sizeof(char)*3); //scratch space for byte calc
      hexkeybyte[2] = 0;

      for(k = 0; k <= length; k+=2) { //convert each pair of hex digits into 
        strncpy(hexkeybyte,args+i+k,2); //a char representation
        wepkey[k/2] = (char)strtol(hexkeybyte, &ptr, 16); //and store in wepkey
      }
      free(hexkeybyte);

      wepkey[(length)/2] = '\0';
      //printf("wepkey: %s\n",wepkey);
      setwepkey = 1;
      
      i = j+1;
      break;
      
    case 'm': //mode
      i++; //skip comma delimiter
      mode = args[++i];
      mode = mode - '0';
      //printf("mode: %d\n",mode);
      i++;
      setmode = 1;
      break;
      
    case 'c': //set channel
      i++;
      channel = args[++i]; 
      channel = channel -'0';
      //printf("channel: %d\n",channel);
      
      i++;
      setchannel = 1;
      break;
      
    case 'i': //static IP
      i+=2;
      for(j=i;j<1024;j++) {
	if(args[j]==',') {j--; break;}
      }
      
      ip = malloc(sizeof(char)*(j-i)+2);
      strncpy(ip,args+i,j-i+1);
      ip[j-i+1] = '\0';
      //printf("IP address: %s\n",ip);
      setip = 1;
      
      i = j+1;     

      break;
      
    case 'n': //netmask 
      i+=2;
      for(j=i;j<1024;j++) {
	if(args[j]==',') {j--; break;}
      }
      
      nm = malloc(sizeof(char)*(j-i)+2);
      strncpy(nm,args+i,j-i+1);
      nm[j-i+1] = '\0';
      //printf("Netmask: %s\n",nm);
      setnm = 1;
      
      i = j+1;     

      break;
      

    case 'b': //Broadcast
      i+=2;
      for(j=i;j<1024;j++) {
	if(args[j]==',') {j--; break;}
      }
      
      bc = malloc(sizeof(char)*(j-i)+2);
      strncpy(bc,args+i,j-i+1);
      bc[j-i+1] = '\0';
      //printf("Broadcast address: %s\n",bc);
      setbc = 1;
      
      i = j+1;     

      break;
      


    case 'g': //Gateway
      i+=2;
      for(j=i;j<1024;j++) {
	if(args[j]==',') {j--; break;}
      }
      
      gw = malloc(sizeof(char)*(j-i)+2);
      strncpy(gw,args+i,j-i+1);
      gw[j-i+1] = '\0';
      //printf("Gateway: %s\n",gw);
      setgw = 1;
      
      i = j+1;     

      break;
      



    default: 
      break;
    }
  }
    
  
  if(setessid) {
    ioctl (fd,SIOCIWFIRSTPRIV +0x1, &ireq); //reset the card

    ireq.u.essid.pointer = (caddr_t) essid;
    ireq.u.essid.length = strlen(essid);
    
    if(ireq.u.essid.length>IW_ESSID_MAX_SIZE) {printf("ESSID too long!\n"); return;}
    
    ireq.u.essid.flags = 1;
    
    for(j = 0;j<500;j++) { //don't loop forever
      result = ioctl(fd, SIOCSIWESSID, &ireq);
      if(result!=-1) break;
      usleep(2000);
    }
    //printf("essid result: %d %d\n",result,j);
  }
 


if(!setwepkey) {
  //printf("WEP is off.");
    ireq.u.encoding.pointer = 0;
    ireq.u.encoding.length = 0;
    ireq.u.encoding.flags = IW_ENCODE_DISABLED;
  }
if(setwepkey) {
    ireq.u.encoding.pointer = (caddr_t) wepkey;
    ireq.u.encoding.length = strlen(wepkey);
    
    if(ireq.u.encoding.length>IW_ENCODING_TOKEN_MAX) {printf("Wepkey too long!\n"); return;}
    
    ireq.u.encoding.flags = 1;
  }
    for(j = 0;j<500;j++) { //don't loop forever
      result = ioctl(fd, SIOCSIWENCODE, &ireq);
      if(result!=-1) break;
      usleep(2000);
    }
    //printf("set wepkey result: %d %d\n",result,j);
  
if(setwepkey)  
    free(wepkey);
 
  if(setmode) {
    if(!mode)
      ireq.u.mode = IW_MODE_INFRA;
    else
      ireq.u.mode = IW_MODE_ADHOC;
    
    
    result = ioctl(fd, SIOCSIWMODE, &ireq);
    //printf("setting mode: %d\n",result);
  }

  if(setip) {
    memset( &ifr, 0, sizeof( struct ifreq ) );
    addrp = (struct sockaddr *)&(ifr.ifr_addr);
    addr= (struct sockaddr_in *)addrp;
    memset(addr, 0, sizeof( struct sockaddr) );
    //    addr->sin_len=sizeof(struct sockaddr_in);
    addr->sin_family=AF_INET;
    addr->sin_addr.s_addr=inet_addr(ip);
    strcpy(ifr.ifr_ifrn.ifrn_name, device);

      for(j = 0;j<500;j++) { //don't loop forever
	result = ioctl(fd, SIOCSIFADDR, &ifr);
	if(result!=-1) break;
	usleep(2000);
      }
      //printf("set IP addr: %d %d\n",result,j);
    free(ip);
  }

  if(setbc) {
    memset( &ifr, 0, sizeof( struct ifreq ) );
    addrp = (struct sockaddr *)&(ifr.ifr_addr);
    addr= (struct sockaddr_in *)addrp;
    memset(addr, 0, sizeof( struct sockaddr) );
    //    addr->sin_len=sizeof(struct sockaddr_in);
    addr->sin_family=AF_INET;
    addr->sin_addr.s_addr=inet_addr(bc);
    strcpy(ifr.ifr_ifrn.ifrn_name, device);

      for(j = 0;j<500;j++) { //don't loop forever
	result = ioctl(fd, SIOCSIFBRDADDR, &ifr);
	if(result!=-1) break;
	usleep(2000);
      }
      //printf("set Broadcast addr: %d %d\n",result,j);
    free(bc);
  }

  if(setnm) {
    memset( &ifr, 0, sizeof( struct ifreq ) );
    addrp = (struct sockaddr *)&(ifr.ifr_addr);
    addr= (struct sockaddr_in *)addrp;
    memset(addr, 0, sizeof( struct sockaddr) );
    //    addr->sin_len=sizeof(struct sockaddr_in);
    addr->sin_family=AF_INET;
    addr->sin_addr.s_addr=inet_addr(nm);
    strcpy(ifr.ifr_ifrn.ifrn_name, device);

      for(j = 0;j<500;j++) { //don't loop forever
	result = ioctl(fd, SIOCSIFNETMASK, &ifr);
	if(result!=-1) break;
	usleep(2000);
      }
      //printf("set Netmask: %d %d\n",result,j);
    free(nm);
  }

  if(setgw) {
    cmd = malloc(1024);
    memset(cmd,0,1024);
    sprintf(cmd,"/sbin/route add default gw %s",gw);
    system(cmd);
    free(cmd);
    free(gw);
 }
    
  
  free(essid);
  if(!setip) {
    cmd = malloc(1024);
    memset(cmd,0,1024);
    sprintf(cmd,"/bin/rm /var/lib/dhcp/dhclient.leases"); 
    system(cmd);
    memset(cmd,0,1024);
    sprintf(cmd,"/sbin/dhclient %s",dev); 
    if(pthread_create(&dhcpThread,NULL,runCommand,cmd) != 0) {
      printf("Error creating dhcp thread\n");
    }
    
  }
  return;
  
}

void *runCommand(void *cmd) {
  pthread_cleanup_push(cmdCleanup,cmd);
  system((char *) cmd);
  pthread_exit(0);
}

void *cmdCleanup(void *cmd) {
  free(cmd);
  return NULL;
}

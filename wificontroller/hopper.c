/******************************************************
 * the hopper fluff
 ******************************************************/


/* The code below was adjusted and added to from the hopper provided
 * at http://airsnort.shmoo.org 
 */



/* orinoco_hopper.c
 * orinoco wireless nic channel scanning utility
 *
 * By Snax <snax@shmoo.com>
 * Copyright (c) 2002 Snax
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * For a copy of the GNU General Public License write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */


#include "wificontroller.h"


/* stuff for hopper */
#include <linux/wireless.h>
#include <sys/time.h>
#include <signal.h>
#include <sys/ioctl.h>
#include "hopper.h"

#define P80211_IFREQ (SIOCIWFIRSTPRIV  + 1)

extern int cardType;


int do_ioctl( unsigned char *);
int max = 11;
int mode = 2;
int chan = 0;


void changeChannel(int x) {

  pthread_mutex_lock(&hop_mutex);
  chan = (chan % max) + 1;
  if (setChannel(chan) < 0) {
    printf("Error hopping channels\n");
  } 
  pthread_mutex_unlock(&hop_mutex);
}



#define MAKE_SYS_CALL
/* 
 * as opposed to making ioctl calls directly.  We can make ioctls 
 * directly if we can tie into the linux-wlan-ng header files
 */

int setChannel( unsigned char channel )
{
   int result = 0;

   static int fd = -1;
   struct iwreq ireq;  //for Orinoco
   int *ptr;
   if (cardType == OTHER) printf("cardType == other???");
   if (cardType == OTHER) return 0;
   if (fd == -1) {
      fd = socket(AF_INET, SOCK_STREAM, 0);
   }
   if (cardType == ORINOCO) {  //patched pcmcia-cs and orinoco_cs
     /* get a socket */
     if ( fd == -1 ) {
       return -1;
      }
      strcpy(ireq.ifr_ifrn.ifrn_name, dev);
      ireq.u.mode = IW_MODE_MONITOR; 
      if (!ioctl( fd, SIOCSIWMODE, &ireq)) { //latest drivers?
	
	ireq.u.freq.e = 0;
	ireq.u.freq.m = channel;  
	result = ioctl( fd, SIOCSIWFREQ, &ireq);
      }
      else { //fallback to old patched drivers
	ptr = (int *) ireq.u.name;
	ptr[0] = mode;
	ptr[1] = channel;
	result = ioctl( fd, SIOCIWFIRSTPRIV + 0x8, &ireq);
      }
   }
   else if (cardType == PRISM) {

#ifndef MAKE_SYS_CALL

      p80211msg_lnxreq_wlansniff_t sniff;
      memset(&sniff, 0, sizeof(p80211msg_lnxreq_wlansniff_t));
      sniff.msgcode = DIDmsg_lnxreq_wlansniff;
      sniff.msglen = sizeof(p80211msg_lnxreq_wlansniff_t);
      strcpy((char*) sniff.devname, dev);

      sniff.enable.did = DIDmsg_lnxreq_wlansniff_enable;
      sniff.enable.len = 4;
      sniff.enable.status = 0;
      sniff.enable.data = P80211ENUM_truth_true;

      sniff.channel.did = DIDmsg_lnxreq_wlansniff_channel;
      sniff.channel.len = 4;
      sniff.channel.status = 0;
      sniff.channel.data = channel;

      sniff.prismheader.did = DIDmsg_lnxreq_wlansniff_prismheader;
      sniff.prismheader.len = 4;
      sniff.prismheader.status = 0;
      sniff.prismheader.data = P80211ENUM_truth_true;

      sniff.keepwepflags.did = DIDmsg_lnxreq_wlansniff_keepwepflags;
      sniff.keepwepflags.len = 4;
      sniff.keepwepflags.status = 0;
      sniff.keepwepflags.data = P80211ENUM_truth_true;

      sniff.resultcode.did = DIDmsg_lnxreq_wlansniff_resultcode;
      sniff.resultcode.status = P80211ENUM_msgitem_status_no_value;
      sniff.resultcode.len = 4;

      result = do_ioctl((uint8_t*) &sniff);
#endif
#ifdef MAKE_SYS_CALL
     char cmd[80];
     sprintf(cmd, "/sbin/wlanctl-ng %s lnxreq_wlansniff enable=true channel=%d prismheader=false keepwepflags=true > /dev/null", dev,channel);
     result = system(cmd);
#endif

 
} 
    

   return result;
}

int resetMonitor() {
   int result = 0;
   int fd;
   int i;
   struct iwreq ireq;  //for Orinoco
   int *ptr;
   struct itimerval tval;

   if (cardType == ORINOCO) { 

    /* get a socket */

     
      fd = socket(AF_INET, SOCK_STREAM, 0);

      if ( fd == -1 ) {
         return -1;
      }
      ptr = (int *) ireq.u.name;
      ptr[0] = 0;
      ptr[1] = 0;
      strcpy(ireq.ifr_ifrn.ifrn_name, dev);
     
      for(i = 0; i<1000; i++) {
	result = ioctl( fd, SIOCIWFIRSTPRIV + 0x8, &ireq);
	if(result != -1 && i>20) break;
      }

   }

   else if (cardType == PRISM) {

   }

   return result;
}


int resetMAC() {

  
   int result = 0;
   int fd;
   int i;
   struct iwreq ireq;  //for Orinoco
   int *ptr;
   struct itimerval tval;

   struct timeval interval = {0, 20000000};


  //reset channel scanning to a long delay--we'll be gone by then

   signal(SIGALRM, changeChannel);
   tval.it_interval = interval;
   tval.it_value = interval;
   setitimer(ITIMER_REAL, &tval, NULL);

   if (cardType == ORINOCO) {  //assumes patched pcmcia-cs-3.1.31 and using orinoco_cs

    /* get a socket */

     
      fd = socket(AF_INET, SOCK_STREAM, 0);

      if ( fd == -1 ) {
         return -1;
      }
      ptr = (int *) ireq.u.name;
      ptr[0] = 0;
      ptr[1] = 0;
      strcpy(ireq.ifr_ifrn.ifrn_name, dev);
     
      for(i = 0; i<1000; i++) {
	result = ioctl( fd, SIOCIWFIRSTPRIV + 0x8, &ireq);
	if(result != -1 && i>20) break;
      }

      for(i = 0; i<1000; i++) {
	result = ioctl( fd, SIOCIWFIRSTPRIV + 0x1, &ireq);
	if(result != -1 && i>20) break;
      }
      close(fd);
     
     //char cmd[80];
      /*
      //sprintf(cmd, "/sbin/iwpriv %s monitor 0 0 > /dev/null",dev);
      //result = system(cmd);
      //sprintf(cmd, "/sbin/iwpriv %s card_reset > /dev/null",dev);
      //result = system(cmd);
      */
      //sprintf(cmd, "/sbin/cardctl eject > /dev/null");
      //result = system(cmd);
      //sprintf(cmd, "/sbin/cardctl insert > /dev/null");
      //result = system(cmd);
      //      sprintf(cmd, "/sbin/ifconfig %s 192.168.1.1 up > /dev/null",dev);
      //      result = system(cmd);
   }

   else if (cardType == PRISM) {
#ifndef MAKE_SYS_CALL
      p80211msg_lnxreq_wlansniff_t sniff;
      memset(&sniff, 0, sizeof(p80211msg_lnxreq_wlansniff_t));
      sniff.msgcode = DIDmsg_lnxreq_wlansniff;
      sniff.msglen = sizeof(p80211msg_lnxreq_wlansniff_t);
      strcpy((char*) sniff.devname, dev);

      sniff.enable.did = DIDmsg_lnxreq_wlansniff_enable;
      sniff.enable.len = 4;
      sniff.enable.data = P80211ENUM_truth_false;

      sniff.channel.did = DIDmsg_lnxreq_wlansniff_channel;
      sniff.channel.status = P80211ENUM_msgitem_status_no_value;
      sniff.channel.len = 4;

      sniff.resultcode.did = DIDmsg_lnxreq_wlansniff_resultcode;
      sniff.resultcode.status = P80211ENUM_msgitem_status_no_value;
      sniff.resultcode.len = 4;

      result = do_ioctl((uint8_t*) &sniff);
#else
      char cmd[80];
      sprintf(cmd, "/sbin/wlanctl-ng %s lnxreq_wlansniff enable=false > /dev/null", dev);
      result = system(cmd);
#endif
   }

   return result;
}


int do_ioctl( unsigned char *userMsg )
{
   int result = -1;

   int fd;
   p80211ioctl_req_t req;
   p80211msg_t *msg = (p80211msg_t *) userMsg;

   strcpy(msg->devname, dev);

   /* set the magic */
   req.magic = P80211_IOCTL_MAGIC;

   /* get a socket */
   fd = socket(AF_INET, SOCK_STREAM, 0);

   if ( fd == -1 ) {
      return result;
   }

   req.len = msg->msglen;
   req.data = msg;   
   strcpy( req.name, dev);
   req.result = 0;

   result = ioctl( fd, P80211_IFREQ, &req);
   close(fd);

   return result;

}




void *hop() {

  struct itimerval tval;
  char cmd[80];
  //this will be the channel scanning interval, currently 0.2 sec
  struct timeval interval = {0, 200000};

  printf("Starting hopper!\n");

  //this sets up the kchannel scanning stuff
  resetMonitor();
  signal(SIGALRM, changeChannel);
  tval.it_interval = interval;
  tval.it_value = interval;
  setitimer(ITIMER_REAL, &tval, NULL);
  for ( ; ; ) {
    /* do the wait cond thing */
    if (pthread_mutex_lock(&stop_hop_mutex) != 0) {
      printf("Error locking on stophop\n");
      exit(1);
    }
    while (stop_hop == 0)
      pthread_cond_wait(&stop_hop_cond, &stop_hop_mutex);
    
    printf("Stopping hopper!\n");
    stop_hop = 0;
  
    if (pthread_mutex_unlock(&stop_hop_mutex) != 0) {
      printf("Error unlocking on stophop\n");
      exit(1);
     }
  resetMAC();  
  //    printf("Unlocked stop_hop_mutex.\n");
    break;
    
  }
  //printf("hopper exiting.\n");
  //  sprintf(cmd,"/sbin/iwpriv %s monitor 0 0",dev);
  // system(cmd);
  stopped_hop = 1;
  pthread_exit(NULL);
  
}

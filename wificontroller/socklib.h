// socklib.cc
/** This is a library of socket utilities
**/

#include <stdio.h>
#include <ctype.h>
#include <sys/types.h>
#include <sys/socket.h>
#include <netinet/in.h>
#include <arpa/inet.h>
#include <netdb.h>
#include <string.h>
#include <stdlib.h>
#include <unistd.h>
#define TRUE 1
#define FALSE 0

union _iunion {
    unsigned char ichar[4];
    unsigned long ilong;
};


/* Given a numeric representation of an IP as a string,
   squeeze_ip returns the long that represents that IP
   */

unsigned long squeeze_ip (char *ipstr)
{
  int ip1, ip2, ip3, ip4;
  union _iunion iunion;


  sscanf(ipstr, "%d.%d.%d.%d", &ip1, &ip2, &ip3, &ip4);
  iunion.ichar[0] = ip1;
  iunion.ichar[1] = ip2;
  iunion.ichar[2] = ip3;
  iunion.ichar[3] = ip4;
  return iunion.ilong;
}

/* given a unsigned char, triplet returns a string containing 
   the numeric representation.
*/
char *triplet(unsigned char in)
{
  char *temp;
  temp = calloc(sizeof(char),3);
  memset(temp,'\0',sizeof(temp));
  temp[2] = in % 10 + '0';
  in /= 10;
  temp[1] = in % 10 + '0';
  in /= 10;
  temp[0] = in % 10 + '0';
  while(temp[0] == '0')
    {
      temp[0] = temp[1];
      temp[1] = temp[2];
      temp[2] = '\0';
    }
  
  return temp;
}
  

/* Given an address stored as a long, unsqueeze_ip returns an ip address
   as a string
*/

char *unsqueeze_ip(unsigned long addr)

{
  char *temp = calloc(sizeof(char),15);
  union _iunion iunion;
  iunion.ilong = addr;
  memset(temp,'\0',sizeof(temp));
  strcpy(temp,triplet(iunion.ichar[0]));
  strcat(temp,".");
  strcat(temp,triplet(iunion.ichar[1]));
  strcat(temp,".");
  strcat(temp,triplet(iunion.ichar[2]));
  strcat(temp,".");
  strcat(temp,triplet(iunion.ichar[3]));
  return temp;
}

/* tests that an address is in the correct form */

int four_octets(char *hname)
{
  int ans;
  int i;
  ans = TRUE;
  for(i=0; i < strlen(hname); ++i)
    if ((hname[i] < '0' || hname[i] > '9') && hname[i] != '.')
      ans = FALSE;
  return ans;
}

/* opens a socket at hostname:port, of type */
int socket_connect(char *hostname, int port , int type)
{
  struct sockaddr_in srvadr;
  struct hostent *hinfo;
  struct in_addr *haddr;
  char **address_list;
  int sockfd;
  
  memset(&srvadr, '\0', sizeof (srvadr));
  
  srvadr.sin_family = AF_INET;
  if(four_octets(hostname)) srvadr.sin_addr.s_addr = squeeze_ip(hostname);
  else {
    hinfo = gethostbyname(hostname);
    if (hinfo == NULL)
      return -1;
    address_list = hinfo->h_addr_list;
    haddr = (struct in_addr *) *address_list;
    srvadr.sin_addr.s_addr = haddr->s_addr;
  }

  srvadr.sin_port = htons(port);
  if((sockfd = socket(AF_INET, type, 0)) == -1)
    return -1;
  if(connect(sockfd, (struct sockaddr *) &srvadr, sizeof(srvadr)) == -1) 
    {
      close(sockfd);
      return -1;
    }
  return sockfd;
}

/* declares a socket binding at port of type*/
 
int socket_declare(int port, int type)
{
  struct sockaddr_in srvadr;
  int sockfd;
  int on = 1;
  if (( sockfd = socket(AF_INET, type, 0)) < 0)
  {
    fprintf(stderr,"Error creating socket.\n");
  return -1;
  }
  setsockopt(sockfd, SOL_SOCKET,SO_REUSEADDR, (void *) &on, sizeof(on));

  memset(&srvadr, '\0', sizeof(srvadr));
  srvadr.sin_family = AF_INET;
  srvadr.sin_addr.s_addr = htonl(INADDR_ANY);
  srvadr.sin_port = htons(port);
  if (bind(sockfd, (struct sockaddr*)&srvadr, sizeof(srvadr))==-1)
      {
	close(sockfd);
	fprintf(stderr,"Error binding socket.\n");
	return -1;
      }
  if(type !=SOCK_DGRAM)
  if (listen(sockfd,5) == -1)
    { 
      close(sockfd);
      fprintf(stderr,"Error listening.\n");
      return -1;
    }
  return sockfd;
}

/* for TCP server connections, you need to accept the socket */

int socket_accept(int insockfd)
{
  int clisockfd;
  int clilen;
  struct sockaddr_in cliadr;
  clilen = sizeof(cliadr);
  clisockfd = accept(insockfd, (struct sockaddr *) &cliadr, &clilen);
  return clisockfd;
}








#include <net/if.h>
#include <stdlib.h>
#include <netinet/in.h>
#include <sys/socket.h>
#include <sys/types.h>
#include <unistd.h>
#include <sys/ioctl.h>
#include "qed_network_NetworkDHCPQuickProbe.h"

JNIEXPORT jstring JNICALL Java_qed_network_NetworkDHCPQuickProbe_getHwAddr(JNIEnv *env, jobject obj, jstring iface)
{
	char buf [2048];
	struct ifconf ic;
	struct ifreq ifr;
	int i;
	int sock;
	char interface[50];
	strcpy(interface, (*env)->GetStringUTFChars(env,iface,0));
	//(*env)->ReleaseStringUTFChars(env, iface, interface);
	
	/* Create an unbound datagram socket to do the SIOCGIFADDR ioctl on. */
	if ((sock = socket (AF_INET, SOCK_DGRAM, IPPROTO_UDP)) < 0)
		perror ("socket");

	/* Get the interface configuration information... */

#ifdef SIOCGIFCONF_ZERO_PROBE
	/* linux will only tell us how long a buffer it wants if we give it
	 * a null buffer first. So, do a dry run to figure out the length.
	 * 
	 * XXX this code is duplicated from below because trying to fold
	 * the logic into the if statement and goto resulted in excesssive
	 * obfuscation. The intent is that unless you run Linux you shouldn't
	 * have to deal with this. */

	ic.ifc_len = 0;
	ic.ifc_ifcu.ifcu_buf = (caddr_t)NULL;
#else
	/* otherwise, we just feed it a starting size, and it'll tell us if
	 * it needs more */

	ic.ifc_len = sizeof buf;
	ic.ifc_ifcu.ifcu_buf = (caddr_t)buf;
#endif

      gifconf_again:
	i = ioctl(sock, SIOCGIFCONF, &ic);

	if (i < 0)
		perror ("ioctl");

#ifdef SIOCGIFCONF_ZERO_PROBE
	/* Workaround for SIOCGIFCONF bug on some Linux versions. */
	if (ic.ifc_ifcu.ifcu_buf == 0 && ic.ifc_len == 0) {
		ic.ifc_len = sizeof buf;
		ic.ifc_ifcu.ifcu_buf = (caddr_t)buf;
		goto gifconf_again;
	}
#endif

	/* If the SIOCGIFCONF resulted in more data than would fit in
	   a buffer, allocate a bigger buffer. */
	if ((ic.ifc_ifcu.ifcu_buf == buf 
#ifdef SIOCGIFCONF_ZERO_PROBE
	     || ic.ifc_ifcu.ifcu_buf == 0
#endif
		) && ic.ifc_len > sizeof buf) {
		ic.ifc_ifcu.ifcu_buf = malloc ((size_t)ic.ifc_len);
		//if (!ic.ifc_ifcu.ifcu_buf)
		//	log_fatal ("Can't allocate SIOCGIFCONF buffer.");
		goto gifconf_again;
#ifdef SIOCGIFCONF_ZERO_PROBE
	} else if (ic.ifc_ifcu.ifcu_buf == 0) {
		ic.ifc_ifcu.ifcu_buf = (caddr_t)buf;
		ic.ifc_len = sizeof buf;
		goto gifconf_again;
#endif
	}

	for (i = 0; i < ic.ifc_len; i++) {
		struct ifreq *ifp = (struct ifreq *)((caddr_t)ic.ifc_req + i);
		if(strcmp(ifp->ifr_ifrn.ifrn_name,interface) == 0)
		{
			struct sockaddr hw;
			int j;
			char addr[50] = "";
			if(ioctl(sock, SIOCGIFHWADDR, ifp) < 0)
				perror("ioctl");
			hw = (struct sockaddr) ifp->ifr_hwaddr;
			for(j=0;j<6;j++)
			{
				if(j<5)
					sprintf(addr+strlen(addr),"%x:",hw.sa_data[j] >= 0 ? hw.sa_data[j] : 256+hw.sa_data[j]);
				else
					sprintf(addr+strlen(addr),"%x",hw.sa_data[j] >= 0 ? hw.sa_data[j] : 256+hw.sa_data[j]);
			}
			return (*env)->NewStringUTF(env,addr);
		}
	}
}

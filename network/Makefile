CC = gcc
CCOPT = -shared -fpic -I/usr/src/Linux/include/ -I/usr/local/java/include/
JNI = javah
JNIFLAGS = -jni

SUBDIRS =

TARGETS = Network.class \
	  NetworkParser.class \
	  NetworkInputStream.class \
	  NetworkConfig.class \
	  NetworkUtils.class \
	  LivenessManager.class \
	  PingPolicy.class \
	  JoinManager.class \


PROJECT_DIR = ../

include $(PROJECT_DIR)/Build.in

#all:: jni lib
all:: lib
clean::
	rm ${PROJECT_DIR}/libhwaddr.so 

#jni: qed_network_NetworkDHCPProbe.h qed_network_NetworkDHCPQuickProbe.h

#qed_network_NetworkDHCPQuickProbe.h :
#	$(JNI) $(JNIFLAGS) qed.network.NetworkDHCPQuickProbe

#qed_network_NetworkDHCPProbe.h :
#	$(JNI) $(JNIFLAGS) qed.network.NetworkDHCPProbe

lib: ${PROJECT_DIR}/libhwaddr.so

${PROJECT_DIR}/libhwaddr.so: NetworkDHCPProbe.c qed_network_NetworkDHCPQuickProbe.h qed_network_NetworkDHCPProbe.h
	$(CC) $(CCOPT) NetworkDHCPProbe.c NetworkDHCPQuickProbe.c -o ${PROJECT_DIR}/libhwaddr.so



#
# Makefile for the src directory
#

CC = gcc -g -ggdb  -pthread
SOURCES = $(wildcard *.c)
OBJS = $(subst .c,.o,$(SOURCES))
LIBC_INCLUDE=/usr/include

ifeq ($(LIBC_INCLUDE)/socketbits.h,$(wildcard $(LIBC_INCLUDE)/socketbits.h))
  ifeq ($(LIBC_INCLUDE)/net/if_packet.h,$(wildcard $(LIBC_INCLUDE)/net/if_packet.h))
    GLIBCFIX=-Iinclude-glibc -include include-glibc/glibc-bugs.h
  endif
endif
ifeq ($(LIBC_INCLUDE)/bits/socket.h,$(wildcard $(LIBC_INCLUDE)/bits/socket.h))
  GLIBCFIX=-Iinclude-glibc -include include-glibc/glibc-bugs.h
endif


INCLUDES =  -I/usr/local/include
LIBS = -L/usr/local/lib -lpcap  -lpthread 

CCOPT=  -O2  -Wall #-ggdb -g3 # -DDEBUG #-Weffc++
CFLAGS = $(CCOPT) $(GLIBCFIX)

VERSION = 0.0000001


all:: wificontroller

wificontroller: $(OBJS)
	$(CC) $(CFLAGS) -o wificontroller $(OBJS) $(LIBS)

depend:
	touch .depend
	makedepend -f.depend -m -Y -- $(SOURCES)
#-I/usr/lib/gcc-lib/i686-pc-linux-gnu/3.2.3/include/g++-v3/ -- $(SOURCES)

clean:
	rm -f *.o
	rm -f *~
	rm -f Makefile.bak
	rm -f a.out

.cc.o:
	$(CC) -c $(CFLAGS) $(INCLUDES) $<


-include .depend

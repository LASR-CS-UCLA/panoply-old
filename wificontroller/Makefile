
#
# Makefile for the src directory
#

CC = gcc -g -ggdb  -pthread
SOURCES = $(wildcard *.c)
OBJS = $(subst .c,.o,$(SOURCES))


INCLUDES =  -I/usr/local/include
LIBS = -L/usr/local/lib -lpcap  -lpthread 

CFLAGS = -Wall  #-ggdb -g3 # -DDEBUG #-Weffc++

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

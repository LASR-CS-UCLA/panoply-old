SUBDIRS = sphere \
	  network \
          discovery \
	  client \
      	  iface  \
          util    \
	  wificontroller \
          policy \
	  
TARGETS = ./.java_version

PROJECT_DIR = .

include Makefile.in

immaculate: clean
	rm -f ./javac
	rm -f ./java_home

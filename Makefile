SUBDIRS = sphere \
	  network \
          discovery \
	  client \
      	  iface  \
	  log   \
          util    \
          policy \
          wificontroller \
	  
TARGETS = ./.java_version

PROJECT_DIR = .

include Makefile.in

immaculate: clean
	rm -f ./javac
	rm -f ./java_home

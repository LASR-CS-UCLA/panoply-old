#!/bin/sh
killall -9 dhclient

export HWADDR=`/sbin/ifconfig \`/sbin/iwconfig  2>&1 | grep IEEE | cut -d' ' -f1 \` | grep HWaddr | cut -d':' -f 2-9 | cut -d' ' -f4`
echo $HWADDR
export IFACE=`/sbin/iwconfig 2>&1 | grep IEEE | cut -d' ' -f1`
export PANOPLY_HOME=/home/kfe/panoply
#export DEBUG="valgrind --tool=helgrind"
#export DEBUG=gdb
/sbin/iwpriv $IFACE monitor 0 0
sleep 1
/sbin/ifconfig $IFACE 192.168.50.50 up 
case "$HWADDR" in

00:02:*)
$DEBUG $PANOPLY_HOME/wificontroller/wificontroller $IFACE 1
;;

00:60:1D:*)
$DEBUG $PANOPLY_HOME/wificontroller/wificontroller $IFACE 1
;;

00:09:*)
$DEBUG $PANOPLY_HOME/wificontroller/wificontroller $IFACE 0
;;
esac
/sbin/iwpriv $IFACE monitor 0 0
/sbin/iwpriv $IFACE card_reset

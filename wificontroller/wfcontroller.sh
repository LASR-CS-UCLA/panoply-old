#!/bin/sh
export HWADDR=`/sbin/ifconfig \`/sbin/iwconfig  2>&1 | grep IEEE | cut -d' ' -f1 \` | grep HWaddr | cut -d':' -f 2-9 | cut -d' ' -f4`
echo $HWADDR
export IFACE=`/sbin/iwconfig 2>&1 | grep IEEE | cut -d' ' -f1`
/sbin/iwpriv $IFACE monitor 0 0
sleep 1
/sbin/ifconfig $IFACE 192.168.1.150 up 
case "$HWADDR" in

00:60:1D:*)
/home/kfe/qed/wificontroller/wificontroller $IFACE 1
;;

00:09:*)
/home/kfe/qed/wificontroller/wificontroller $IFACE 0
;;
esac

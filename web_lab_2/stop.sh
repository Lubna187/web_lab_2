#!/bin/sh
# Run ON HELIOS: stops Apache and the Java server
httpd -f $HOME/httpd-root/httpd.conf -k stop
pkill -u "$(id -un)" -f server.jar
echo "Stopped"

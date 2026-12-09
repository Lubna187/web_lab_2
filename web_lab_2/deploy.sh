#!/bin/sh
# Run this ON HELIOS from the project folder:  sh deploy.sh
# Builds the Java server, copies files to ~/httpd-root and (re)starts Java + Apache.

JAVA_PORT=24650                      # must match FastCgiExternalServer in httpd/httpd.conf
PROJECT=$(cd "$(dirname "$0")" && pwd)
ROOT=$HOME/httpd-root

# 1. stop old processes (errors are ignored on the first run)
httpd -f $ROOT/httpd.conf -k stop 2>/dev/null
pkill -u "$(id -un)" -f server.jar 2>/dev/null
sleep 1

# 2. folders and files for Apache
mkdir -p $ROOT/fcgi-bin $ROOT/mutex-dir
rm -rf $ROOT/static
cp -r $PROJECT/static $ROOT/static
cp $PROJECT/httpd/httpd.conf $ROOT/httpd.conf

# 3. build the Java server and put it where Apache expects it
(cd $PROJECT/server && sh build.sh) || exit 1
cp $PROJECT/server/server.jar $ROOT/fcgi-bin/server.jar

# 4. start the Java FastCGI server in the background, then Apache
cd $ROOT/fcgi-bin
nohup java -DFCGI_PORT=$JAVA_PORT -jar server.jar > $ROOT/server.log 2>&1 &
sleep 2
httpd -f $ROOT/httpd.conf -k start

echo "Started. Open http://localhost:8080/ after: ssh -p 2222 s470649@se.ifmo.ru -L 8080:localhost:24649"

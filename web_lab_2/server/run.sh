#!/bin/sh
# Starts the FastCGI server. The port must match FastCgiExternalServer in httpd.conf
java -DFCGI_PORT=24001 -jar server.jar

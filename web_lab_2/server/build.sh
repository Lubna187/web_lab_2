#!/bin/sh
# Compiles the server into server.jar (fastcgi-lib classes go inside the jar)
set -e
rm -rf out && mkdir out
javac -encoding UTF-8 -cp lib/fastcgi-lib.jar -d out $(find src -name "*.java")
(cd out && jar xf ../lib/fastcgi-lib.jar com)
jar cfe server.jar Main -C out .
rm -rf out
echo "Built server.jar"

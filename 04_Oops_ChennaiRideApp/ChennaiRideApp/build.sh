#!/usr/bin/env bash
set -euo pipefail
rm -rf out
mkdir -p out
find src -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d out
java -cp out com.ridehailing.app.Main
java -cp out com.ridehailing.check.SelfCheck

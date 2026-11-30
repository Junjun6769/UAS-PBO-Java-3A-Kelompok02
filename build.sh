#!/bin/sh
rm -rf out && mkdir out
javac -d out $(find src -name "*.java") && jar cfm release/JunDidSports.jar manifest.txt -C out .

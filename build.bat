@echo off
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
jar cfm release\JunDidSports.jar manifest.txt -C out .
del sources.txt

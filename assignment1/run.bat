@echo off
mvn clean compile exec:java
if errorlevel 1 pause

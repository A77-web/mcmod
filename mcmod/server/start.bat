@echo off
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-11.0.31.11-hotspot
"%JAVA_HOME%\bin\java" -Xms1G -Xmx4G -jar server.jar nogui
pause

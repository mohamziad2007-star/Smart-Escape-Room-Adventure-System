@echo off
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java | findstr /v /i "ScenarioGUI.java Main_game_card_layout.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt || exit /b 1
java -cp out gui.Main

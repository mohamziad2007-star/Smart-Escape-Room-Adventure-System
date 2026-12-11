#!/usr/bin/env bash
# Compile everything under ./src and launch the app.
set -e
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src -name '*.java' ! -name 'ScenarioGUI.java' ! -name 'Main_game_card_layout.java')
java -cp out gui.Main

@echo off
REM Run after run.bat has compiled successfully. Needs JDK 14+ (and WiX Toolset for --type exe/msi).
if exist dist rmdir /s /q dist
mkdir dist
jar --create --file dist\EscapeRoom.jar --main-class gui.Main -C out .
jpackage --type app-image --name SmartEscapeRoom --input dist --main-jar EscapeRoom.jar --main-class gui.Main --dest release
REM add:  --icon icon.ico   and change --type to exe for an installer

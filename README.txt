This mod uses the Forge Minecraft framework.

To build your own jar from the sourcecode:
- Clone repo
- Open cmd or similar in the root folder of the repo ("cd ./FastProjectileFix")
- run "gradlew"
- OPTIONAL: run "gradlew genVSCodeRuns"
- run "gradlew build" (You must have gradle and java setup on your machine)

After that you can find the generated .jar file at following location:
"./FastProjectileFix/build/libs/fastprojectilefix-##Version Number##.jar" 



After switching minecraft / forge version: (probably some duplicate steps)

.\gradlew.bat --stop
.\gradlew.bat clean
.\gradlew.bat genVSCodeRuns
.\gradlew.bat 
.\gradlew.bat build
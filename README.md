# hateoas-demo — VS Code setup for Kotlin + Spring Boot

Quick steps to get a working environment in VS Code.

1) Install recommended extensions (Extensions view Ctrl+Shift+X):
- `vscjava.vscode-java-pack`
- `fwcd.kotlin`
- `pivotal.vscode-spring-boot`
- `richardwillis.vscode-gradle` (Gradle tasks)
- `redhat.vscode-yaml`

2) Make the Gradle wrapper executable:
```bash
chmod +x ./gradlew
```

3) Set `JAVA_HOME` (Linux example). Replace the path with your JDK 21 installation:
```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
```

4) Use the Gradle extension or run tasks from the Command Palette / Terminal:
```bash
./gradlew build
./gradlew bootRun
./gradlew test
```

5) If the Gradle panel in VS Code doesn't show tasks: open Command Palette → `Gradle: Refresh Tasks`.

Notes:
- If your JDK is installed elsewhere, update the path in `.vscode/settings.json` (`java.home` and `java.configuration.runtimes`).
- The repository already contains VS Code helpers: `.vscode/extensions.json`, `.vscode/launch.json`, and `.vscode/tasks.json`.

## Using SDKMAN to install Java

If you manage Java with SDKMAN, install a Java 21 JDK and make it the default for your shell.

1. List available JVMs and find a Java 21 identifier:

```bash
sdk list java
```

2. Install a Java 21 distribution (replace `<id>` with the identifier you chose):

```bash
sdk install java <id>
sdk default java <id>
```

3. Verify Java is available and points to the SDKMAN installation:

```bash
java -version
echo $JAVA_HOME
```

4. Important: launch VS Code from the same terminal so it inherits the SDKMAN `JAVA_HOME`:

```bash
code .
```

Then use the Gradle tasks or run the wrapper:

```bash
chmod +x ./gradlew
./gradlew build
```

If you prefer not to launch VS Code from the terminal, you can set the `java.home` setting in `.vscode/settings.json` to the SDKMAN path shown by `echo $JAVA_HOME`.


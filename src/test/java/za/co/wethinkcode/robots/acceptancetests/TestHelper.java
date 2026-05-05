package za.co.wethinkcode.robots.acceptancetests;

import org.junit.jupiter.api.AfterEach;

import java.io.IOException;

public abstract class TestHelper {
    private static final ThreadLocal<String> testServerArgs = new ThreadLocal<>();
    private Process serverProcess;

    protected abstract String getDefaultServerArgs();

    protected void setTestServerArgs(String args) {
        testServerArgs.set(args);
    }


    void startServer() throws IOException, InterruptedException {
        String serverBinary = System.getProperty("serverBinary", "target/robot-world-3.0.0-SNAPSHOT");
//        String serverBinary = System.getProperty("serverBinary", "src/main/java/libs/reference-server-0.2.3");

        String args = testServerArgs.get();
        if (args == null) {
            args = getDefaultServerArgs();
        }

        String[] serverCmd = buildCommand(serverBinary, args);
        ProcessBuilder builder = new ProcessBuilder(serverCmd);
//        builder.redirectOutput(ProcessBuilder.Redirect.INHERIT);
        // builder.redirectError(ProcessBuilder.Redirect.INHERIT);
        serverProcess = builder.start();
        Thread.sleep(1000);
    }


    @AfterEach
    void stopServer() {
        if (serverProcess != null && serverProcess.isAlive()) {
            serverProcess.destroy();
            try {
                serverProcess.waitFor();
            } catch (InterruptedException ignored) {
            }
        }
        testServerArgs.remove(); // cleanup
    }

    private String[] buildCommand(String binary, String args) {
        return ("java -jar " + binary + ".jar " + args).split(" ");
    }
}

package br.com.smagalhaes.monitor;

import java.io.IOException;
import java.util.List;

public class ProcessKiller {
    public static void killProcessesForcefully(List<String> processes) {
        for (String p : processes) {
            try {
                // Windows: taskkill /F /IM <process>
                new ProcessBuilder("taskkill", "/F", "/IM", p).start().waitFor();
            } catch (IOException | InterruptedException e) {
                System.err.println("Erro ao terminar processo " + p + ": " + e.getMessage());
            }
        }
    }
}


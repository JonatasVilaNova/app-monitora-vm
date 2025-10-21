package br.com.smagalhaes.monitor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MonitorService {
    private final Config cfg;
    private final ObjectMapper mapper = new ObjectMapper();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public MonitorService(Config cfg) {
        this.cfg = cfg;
    }

    public void start() {
        Runnable task = () -> {
            try {
                log("Enviando status para " + cfg.url_monitoramento);
                var payload = mapper.createObjectNode();
                payload.put("maquina", cfg.maquina);
                payload.put("qt_minutos_sem_log", cfg.qt_minutos_sem_log);
                payload.put("bot_monitoramento", cfg.bot_monitoramento);

                String resp = HttpClientUtil.postJson(cfg.url_monitoramento, payload);
                log("Resposta: " + resp);

                JsonNode node = mapper.readTree(resp);
                boolean inReiniciarVm = node.path("IN_REINICIAR_VM").asBoolean(false);
                boolean inFatal = node.path("IN_FATAL_ERROR").asBoolean(false);
                boolean inReiniciarFluxo = node.path("IN_REINICIAR_FLUXO").asBoolean(false);

                // Prioridade 1: Reiniciar VM
                if (inReiniciarVm) {
                    log("IN_REINICIAR_VM = true -> Reiniciando máquina");
                    restartMachine();
                    return;
                }

                // Prioridade 2: Fatal error
                if (inFatal) {
                    log("IN_FATAL_ERROR = true -> Enviando logs");
                    var logPayload = mapper.createObjectNode();
                    logPayload.put("maquina", cfg.maquina);
                    logPayload.put("bot_monitoramento", cfg.bot_monitoramento);
                    logPayload.put("in_fatal_error", true);
                    try {
                        HttpClientUtil.postJson(cfg.url_envio_logs, logPayload);
                    } catch (Exception e) {
                        log("Erro ao enviar logs: " + e.getMessage());
                    }
                    return;
                }

                // Prioridade 3: Reiniciar fluxo
                if (inReiniciarFluxo) {
                    log("IN_REINICIAR_FLUXO = true -> Fechando processos e executando .bat");
                    List<String> processes = Arrays.asList("chrome.exe", "msedge.exe", "PAD.Console.Host.exe", "OSGT.exe");
                    // Adiciona padrão para "javaw.exe" e "java.exe" para aplicativos Java
                    processes.add("javaw.exe");
                    processes.add("java.exe");
                    ProcessKiller.killProcessesForcefully(processes);

                    // Executa o bat
                    try {
                        new ProcessBuilder("cmd.exe", "/c", cfg.caminho_bat_fluxo).start();
                        log("Executado .bat: " + cfg.caminho_bat_fluxo);
                    } catch (IOException e) {
                        log("Erro ao executar .bat: " + e.getMessage());
                    }
                }

            } catch (Exception e) {
                log("Erro na tarefa de monitoramento: " + e.getMessage());
            }
        };

        // Agendamento: executa a cada 1 minuto
        scheduler.scheduleAtFixedRate(task, 0, 1, TimeUnit.MINUTES);
        log("MonitorService iniciado (execução a cada 1 minuto)");
    }

    private void restartMachine() {
        try {
            // Windows: shutdown /r /t 0
            new ProcessBuilder("shutdown", "/r", "/t", "0").start();
        } catch (IOException e) {
            log("Erro ao tentar reiniciar máquina: " + e.getMessage());
        }
    }

    private void log(String msg) {
        String linha = LocalDateTime.now().format(df) + " - " + msg;
        System.out.println(linha);
        try (FileWriter fw = new FileWriter(Paths.get("monitor_service.log").toFile(), true)) {
            fw.write(linha + System.lineSeparator());
        } catch (IOException ignored) {
        }
    }

    public void stop() {
        scheduler.shutdownNow();
        log("MonitorService parado");
    }
}


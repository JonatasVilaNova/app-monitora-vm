package br.com.smagalhaes.monitor;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;

public class Config {
    public String maquina;
    public int qt_minutos_sem_log;
    public String bot_monitoramento;
    public String url_monitoramento;
    public String url_envio_logs;
    public String caminho_bat_fluxo;

    public static Config load(String path) throws IOException {
        ObjectMapper m = new ObjectMapper();
        return m.readValue(new File(path), Config.class);
    }
}


package br.com.smagalhaes.monitor;

public class App {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Uso: java -jar service-monitoramento.jar <caminho_config.json>");
            System.exit(1);
        }
        String cfgPath = args[0];
        Config cfg = Config.load(cfgPath);

        MonitorService svc = new MonitorService(cfg);
        svc.start();

        // Mantém a aplicação rodando
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            svc.stop();
        }));

        Thread.currentThread().join();
    }
}


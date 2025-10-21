# Service de Monitoramento (Java)

## Requisitos
- Java 17+
- Maven
- Windows (para reinício/execução de .bat e fechamento de processos) -- adaptações mínimas para Linux

## Como compilar

1. `mvn clean package`
2. Gerar jar: target/service-monitoramento-1.0-SNAPSHOT.jar

## Como rodar

`java -jar target/service-monitoramento-1.0-SNAPSHOT.jar path/to/config.json`

Observação: o agendador de tarefas do Windows pode ser usado para iniciar o JAR com 15 minutos de atraso.

## O que faz
- Lê `config.json` (parâmetros de máquina, URLs, caminho do .bat)
- A cada 1 minuto envia o JSON de monitoramento para `url_monitoramento`
- Trata as respostas com prioridade: IN_REINICIAR_VM > IN_FATAL_ERROR > IN_REINICIAR_FLUXO
- Reinício forçado do SO, envio de logs para `url_envio_logs`, encerramento forçado de processos e execução de .bat
- Registra logs locais em arquivo


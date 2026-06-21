import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Cliente de benchmark de vazao.
 * Dispara N clientes simultaneos que ficam fazendo requisicoes
 * continuamente durante um intervalo de tempo fixo, contabilizando
 * quantas requisicoes completas foram concluidas.
 *
 * Uso: java ClienteCarga <porta>
 * Ex.:  java ClienteCarga 9001  -> testa o ServidorSequencial
 *       java ClienteCarga 9002  -> testa o ServidorThreadNova
 *       java ClienteCarga 9003  -> testa o ServidorPool
 */
public class ClienteCarga {

    public static void main(String[] args) throws InterruptedException {
        int porta = args.length > 0 ? Integer.parseInt(args[0]) : 9001;

        int clientesSimultaneos = 200;
        int duracaoTesteSegundos = 5;

        AtomicInteger requisicoesOk = new AtomicInteger(0);

        long inicio = System.currentTimeMillis();
        long fim = inicio + (duracaoTesteSegundos * 1000L);

        Runnable tarefaCliente = () -> {
            int contador = 0;
            while (System.currentTimeMillis() < fim) {
                try (Socket socket = new Socket("localhost", porta);
                     PrintWriter saida = new PrintWriter(socket.getOutputStream(), true);
                     BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                    String codigo = "100" + (1 + (contador % 9)); // alterna entre 1001 e 1009
                    saida.println(codigo);
                    entrada.readLine(); // aguarda a resposta do servidor
                    requisicoesOk.incrementAndGet();
                    contador++;
                } catch (Exception e) {
                    // conexao recusada/erro: apenas nao conta a requisicao
                }
            }
        };

        Thread[] threads = new Thread[clientesSimultaneos];
        for (int i = 0; i < clientesSimultaneos; i++) {
            threads[i] = new Thread(tarefaCliente);
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }

        int total = requisicoesOk.get();
        int vazao = total / duracaoTesteSegundos;

        System.out.println("Porta testada: " + porta);
        System.out.println("Total de requisicoes concluidas: " + total);
        System.out.println("Vazao media: " + vazao + " requisicoes por segundo (RPS)");
    }
}

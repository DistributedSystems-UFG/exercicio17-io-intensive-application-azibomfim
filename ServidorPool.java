import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Versao 3: Multi-threaded com pool de threads.
 * Um conjunto fixo de threads e criado uma unica vez e reaproveitado
 * para atender as conexoes, evitando o custo de criar/destruir uma
 * thread a cada requisicao.
 */
public class ServidorPool {

    private static final int PORTA = 9003;
    private static final int TAMANHO_POOL = 100;

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(TAMANHO_POOL);

        try (ServerSocket servidor = new ServerSocket(PORTA)) {
            System.out.println("ServidorPool ouvindo na porta " + PORTA
                    + " (pool de " + TAMANHO_POOL + " threads)");

            while (true) {
                Socket conexao = servidor.accept();
                pool.submit(() -> atender(conexao)); // delega para uma thread existente no pool
            }
        } finally {
            pool.shutdown();
        }
    }

    private static void atender(Socket conexao) {
        try (conexao; PrintWriter saida = new PrintWriter(conexao.getOutputStream(), true)) {
            String codigo = lerCodigo(conexao);
            String resposta = RepositorioProdutos.buscarPorCodigo(codigo);
            saida.println(resposta);
        } catch (Exception e) {
            System.err.println("Falha ao atender conexao: " + e.getMessage());
        }
    }

    private static String lerCodigo(Socket conexao) throws Exception {
        var leitor = new java.io.BufferedReader(new java.io.InputStreamReader(conexao.getInputStream()));
        return leitor.readLine();
    }
}

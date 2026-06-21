import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Versao 2: Multi-threaded com thread criada por requisicao.
 * A cada conexao aceita, uma nova Thread e instanciada e iniciada
 * exclusivamente para atender aquele cliente, permitindo que varias
 * requisicoes sejam processadas em paralelo.
 */
public class ServidorThreadNova {

    private static final int PORTA = 9002;

    public static void main(String[] args) throws Exception {
        try (ServerSocket servidor = new ServerSocket(PORTA)) {
            System.out.println("ServidorThreadNova ouvindo na porta " + PORTA);

            while (true) {
                Socket conexao = servidor.accept();
                new Thread(() -> atender(conexao)).start(); // thread nova a cada requisicao
            }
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

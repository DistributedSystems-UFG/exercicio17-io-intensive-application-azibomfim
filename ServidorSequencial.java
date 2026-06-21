import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Versao 1: Single-threaded.
 * Uma unica thread aceita as conexoes e tambem processa cada requisicao,
 * uma de cada vez. Enquanto uma requisicao nao termina (inclusive a
 * leitura do arquivo em disco), nenhuma outra conexao e atendida.
 */
public class ServidorSequencial {

    private static final int PORTA = 9001;

    public static void main(String[] args) throws Exception {
        try (ServerSocket servidor = new ServerSocket(PORTA)) {
            System.out.println("ServidorSequencial ouvindo na porta " + PORTA);

            while (true) {
                Socket conexao = servidor.accept();
                atender(conexao); // processamento na mesma thread do accept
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

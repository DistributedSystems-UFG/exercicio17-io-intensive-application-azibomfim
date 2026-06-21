import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Classe responsavel por acessar o catalogo.txt em disco e localizar
 * um produto pelo codigo informado. Centraliza a operacao de I/O
 * (leitura de arquivo) usada pelas tres versoes do servidor.
 */
public class RepositorioProdutos {

    private static final Path ARQUIVO = Path.of("catalogo.txt");

    /**
     * Busca um produto pelo codigo. Cada chamada le o arquivo do disco,
     * o que torna a operacao I/O-bound (proposital para o exercicio).
     */
    public static String buscarPorCodigo(String codigo) throws IOException, InterruptedException {
        // Simula a latencia de um disco/arquivo remoto mais lento
        Thread.sleep(40);

        List<String> linhas = Files.readAllLines(ARQUIVO);
        for (String linha : linhas) {
            String[] campos = linha.split(";");
            if (campos.length == 3 && campos[0].equals(codigo)) {
                return "OK;" + campos[0] + ";" + campos[1] + ";" + campos[2];
            }
        }
        return "NAO_ENCONTRADO;" + codigo;
    }
}

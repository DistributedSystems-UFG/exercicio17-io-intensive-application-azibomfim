# Atividade 17 — Aplicação I/O Intensive

Serviço acessível via rede (sockets TCP) que consulta um catálogo de
produtos (`catalogo.txt`) e retorna os dados ao cliente, implementado em
três versões com diferentes modelos de concorrência.

## Estrutura

- `catalogo.txt` — arquivo de dados consultado pelo servidor.
- `RepositorioProdutos.java` — operação de leitura: busca um produto por
  código no arquivo em disco (com uma latência artificial de 40ms para
  simular I/O lento).
- `ServidorSequencial.java` — **versão single-threaded** (porta 9001).
  Uma única thread aceita e processa as requisições, uma de cada vez.
- `ServidorThreadNova.java` — **versão multi-threaded com thread por
  requisição** (porta 9002). A cada conexão aceita, uma nova `Thread` é
  criada para atendê-la.
- `ServidorPool.java` — **versão multi-threaded com pool de threads**
  (porta 9003). Usa `Executors.newFixedThreadPool(100)` para reutilizar
  um conjunto fixo de threads.
- `ClienteCarga.java` — cliente de benchmark: dispara 200 clientes
  simultâneos por 5 segundos, cada um enviando o código de um produto e
  lendo a resposta, contabilizando o total de requisições concluídas.

## Como rodar

```bash
javac *.java

# Em terminais separados, suba a versão desejada:
java ServidorSequencial      # porta 9001
java ServidorThreadNova      # porta 9002
java ServidorPool            # porta 9003

# Em outro terminal, rode o benchmark contra a porta do servidor ativo:
java ClienteCarga 9001
```

## Comparação de vazão (RPS)

Duas execuções de 5 segundos cada, 200 clientes simultâneos:

| Versão                          | Execução 1 | Execução 2 |
|----------------------------------|-----------:|-----------:|
| Single-threaded                  |   63 RPS   |   62 RPS   |
| Thread por requisição            | 1260 RPS   | 1157 RPS   |
| Thread Pool (100 threads)        | 1868 RPS   | 1793 RPS   |

### Análise

A versão **single-threaded** é, de longe, a mais lenta: como o `accept()`
e o processamento (incluindo a leitura do arquivo, que tem uma latência
artificial de 40ms) acontecem na mesma thread, cada requisição precisa
esperar a anterior terminar por completo. Isso limita a vazão a pouco
mais de 60 RPS, próximo do teórico (1 requisição a cada ~40-50ms).

A versão **thread por requisição** já apresenta um ganho expressivo de
vazão, pois várias requisições podem ter sua leitura de arquivo em
andamento ao mesmo tempo, em threads diferentes. O ponto fraco dessa
abordagem é que ela não limita o número de threads: sob carga alta, o
overhead de criar e destruir milhares de threads passa a competir com o
próprio trabalho útil, o que explica a vazão um pouco menor e mais
variável entre as execuções quando comparada ao pool.

A versão com **pool de threads** obteve a maior vazão e o resultado mais
estável entre as duas execuções. Por reaproveitar um número fixo de
threads (100) já criadas, ela evita o custo de criação/destruição
constante de threads e ainda contém a quantidade de threads simultâneas
em um valor controlado, equilibrando paralelismo com o overhead de
gerenciamento.

**Conclusão:** para uma aplicação I/O-bound como esta, paralelizar o
atendimento das requisições é essencial (a versão single-threaded é
ordens de grandeza mais lenta). Entre as duas versões paralelas, o pool
de threads se mostrou a melhor opção, entregando a maior vazão com
overhead controlado.

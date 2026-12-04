
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

// Classe responsável por apresentar o menu de opções no terminal.
public class MenuProdutos {

    // Scanner utilizado para ler os dados digitados pelo usuário.
    private static final Scanner teclado = new Scanner(System.in);

    // Objeto ProdutoDAO responsável por acessar o banco de dados.
    private static final ProdutoDAO dao = new ProdutoDAO();

    // Método principal: inicia a execução do programa.
    public static void main(String[] args) {
        int opcao;

        // Repete o menu enquanto o usuário não escolher a opção 0.
        do {
            System.out.println();
            System.out.println("=== PRODUTOS == EMPRESA A ===");
            System.out.println("1-Cadastrar  2-Listar  3-Alterar  4-Excluir");
            System.out.println("5-Buscar código  6-Estoque baixo  7-Valor estoque  8-Pesquisar descrição  0-Sair");

            // Recebe a opção escolhida pelo usuário.
            opcao = lerInteiro("Opção: ");

            try {
                // Verifica a opção escolhida e executa o método correspondente.
                switch (opcao) {
                    case 1 -> cadastrar();          // Cadastra um produto.
                    case 2 -> listar();             // Lista todos os produtos.
                    case 3 -> alterar();            // Altera um produto.
                    case 4 -> excluir();            // Exclui um produto.
                    case 5 -> buscarCodigo();       // Pesquisa pelo código.
                    case 6 -> estoqueBaixo();       // Consulta estoque baixo.
                    case 7 -> valorEstoque();       // Calcula o valor do estoque.
                    case 8 -> pesquisarDescricao(); // Pesquisa pela descrição.
                    case 0 -> System.out.println("Fim do programa.");
                    default -> System.out.println("Opção inválida.");
                }

            } catch (SQLException e) {
                // Captura e mostra erros que acontecem durante o acesso ao banco.
                System.out.println("Erro no banco de dados: " + e.getMessage());
            }

        } while (opcao != 0);
    }

    // Método responsável por cadastrar um novo produto.
    private static void cadastrar() throws SQLException {

        // Solicita os dados do produto.
        String codigo = lerTexto("Código: ");
        String descricao = lerTexto("Descrição: ");
        double preco = lerDecimal("Preço (R$): ");
        int estoque = lerInteiro("Estoque: ");

        // Verifica se os dados informados são válidos.
        // Se forem inválidos, interrompe o cadastro.
        if (!validar(codigo, descricao, preco, estoque)) return;

        // Cria um objeto Produto e envia seus dados ao DAO para inserir no banco.
        // O ID é zero porque será gerado pelo banco de dados.
        dao.inserir(new Produto(0, codigo, descricao, preco, estoque));

        System.out.println("Produto cadastrado!");
    }

    // Método responsável por listar todos os produtos cadastrados.
    private static void listar() throws SQLException {

        // Busca os produtos no banco de dados através do DAO.
        List<Produto> produtos = dao.listar();

        // Exibe o cabeçalho das colunas.
        System.out.printf("%-4s %-9s %-28s %10s %8s%n",
                "ID", "Código", "Descrição", "Preço", "Estoque");

        // Percorre a lista e mostra os dados de cada produto.
        for (Produto p : produtos) {
            System.out.printf("%-4d %-9s %-28s %10.2f %8d%n",
                    p.getId(), p.getCodigo(), p.getDescricao(), p.getPreco(), p.getEstoque());
        }

        // Informa quantos produtos foram encontrados.
        System.out.println(produtos.size() + " produto(s).");
    }

    // Método responsável por alterar um produto existente.
    private static void alterar() throws SQLException {

        // Solicita o ID do produto que será alterado.
        int id = lerInteiro("ID do produto: ");

        // Solicita as novas informações do produto.
        String descricao = lerTexto("Nova descrição: ");
        double preco = lerDecimal("Novo preço (R$): ");
        int estoque = lerInteiro("Novo estoque: ");

        // Verifica se a descrição está preenchida e se os valores são válidos.
        if (descricao.isBlank() || preco < 0 || estoque < 0) {
            System.out.println("Descrição obrigatória; preço e estoque não podem ser negativos.");
            return;
        }

        // Cria um objeto Produto com o ID e os novos dados.
        // O código fica vazio porque o método atualizar do DAO não altera esse campo.
        Produto p = new Produto(id, "", descricao, preco, estoque);

        // Envia o objeto ao DAO para atualizar o registro no banco.
        // Se retornar mais de zero, significa que um produto foi alterado.
        if (dao.atualizar(p) > 0) System.out.println("Produto alterado!");
        else System.out.println("Nenhum produto com o ID " + id + ".");
    }

    // Método responsável por excluir um produto.
    private static void excluir() throws SQLException {

        // Solicita o ID do produto que será excluído.
        int id = lerInteiro("ID do produto: ");

        // Pergunta se o usuário confirma a exclusão.
        String resposta = lerTexto("Confirma a exclusão (S/N)? ");

        // Verifica se a resposta é S, ignorando letras maiúsculas ou minúsculas.
        if (resposta.equalsIgnoreCase("S")) {

            // Solicita ao DAO que exclua o produto pelo ID.
            if (dao.excluir(id) > 0) System.out.println("Produto excluído!");
            else System.out.println("Nenhum produto com o ID " + id + ".");
        }
    }

    // Método responsável por validar os dados do produto.
    private static boolean validar(String codigo, String descricao, double preco, int estoque) {

        // Verifica se os campos estão vazios, se ultrapassam os limites
        // de caracteres ou se preço e estoque são negativos.
        if (codigo.isBlank() || codigo.length() > 10 || descricao.isBlank()
                || descricao.length() > 100 || preco < 0 || estoque < 0) {

            System.out.println("Confira os campos: código (até 10), descrição (até 100), preço e estoque não negativos.");

            // Retorna false quando os dados são inválidos.
            return false;
        }

        // Retorna true quando todos os dados são válidos.
        return true;
    }

    // Método utilizado para ler textos digitados pelo usuário.
    private static String lerTexto(String pergunta) {

        // Exibe a pergunta no terminal.
        System.out.print(pergunta);

        // Lê o texto digitado e remove espaços das extremidades.
        return teclado.nextLine().trim();
    }

    // Método utilizado para ler números inteiros.
    private static int lerInteiro(String pergunta) {

        // Continua solicitando até o usuário digitar um número inteiro válido.
        while (true) {
            try {
                // Converte o texto digitado para inteiro.
                return Integer.parseInt(lerTexto(pergunta));

            } catch (NumberFormatException e) {
                // Exibe mensagem quando o usuário digita algo que não é inteiro.
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    // Método utilizado para ler números decimais, como o preço.
    private static double lerDecimal(String pergunta) {

        // Continua solicitando até receber um número válido.
        while (true) {
            try {
                // Substitui vírgula por ponto e converte o texto para double.
                double valor = Double.parseDouble(lerTexto(pergunta).replace(",", "."));

                // Verifica se o valor é negativo.
                if (valor < 0) {
                    System.out.println("Digite um valor igual ou maior que zero.");
                    continue;
                }

                // Retorna o número válido.
                return valor;

            } catch (NumberFormatException e) {
                // Exibe mensagem quando o valor digitado não é um número válido.
                System.out.println("Digite um número, por exemplo 37,50.");
            }
        }
    }

    // Método responsável por buscar um produto pelo código.
    private static void buscarCodigo() throws SQLException {

        // Solicita o código do produto.
        String codigo = lerTexto("Código do produto: ");

        // Pesquisa o produto no banco através do DAO.
        Produto p = dao.buscarPorCodigo(codigo);

        // Verifica se o produto foi encontrado.
        if (p == null) {
            System.out.println("Produto não encontrado.");
        } else {
            // Exibe as informações do produto encontrado.
            System.out.printf("%s - %s | R$ %.2f | Estoque: %d%n",
                    p.getCodigo(), p.getDescricao(), p.getPreco(), p.getEstoque());
        }
    }

    // Método responsável por listar produtos com estoque abaixo de um limite.
    private static void estoqueBaixo() throws SQLException {

        // Solicita a quantidade limite de estoque.
        int limite = lerInteiro("Limite de estoque: ");

        // Busca no banco os produtos que estão abaixo desse limite.
        List<Produto> produtos = dao.listarEstoqueBaixo(limite);

        // Verifica se encontrou algum produto.
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto abaixo do limite.");
            return;
        }

        // Percorre a lista e exibe os produtos encontrados.
        for (Produto p : produtos) {
            System.out.printf("%s - %s | Estoque: %d%n",
                    p.getCodigo(), p.getDescricao(), p.getEstoque());
        }
    }

    // Método responsável por calcular o valor total do estoque.
    private static void valorEstoque() throws SQLException {

        // Chama o DAO para calcular o valor total e exibe o resultado.
        System.out.printf("Valor total do estoque: R$ %.2f%n", dao.valorTotalEstoque());
    }

    // Método responsável por pesquisar produtos pela descrição.
    private static void pesquisarDescricao() throws SQLException {

        // Solicita um trecho da descrição que será pesquisado.
        String trecho = lerTexto("Trecho da descrição: ");

        // Busca os produtos que possuem esse trecho na descrição.
        List<Produto> produtos = dao.buscarPorDescricao(trecho);

        // Verifica se encontrou algum produto.
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto encontrado.");
            return;
        }

        // Percorre e mostra os produtos encontrados.
        for (Produto p : produtos) {
            System.out.printf("%s - %s | R$ %.2f | Estoque: %d%n",
                    p.getCodigo(), p.getDescricao(), p.getPreco(), p.getEstoque());
        }
    }
}


import java.sql.Connection; // Permite criar uma conexão com o banco de dados.
import java.sql.DriverManager; // Gerencia a conexão entre o Java e o banco de dados.
import java.sql.SQLException; // Trata erros relacionados ao banco de dados.

public class TesteConexao {

    public static void main(String[] args) {

        // Endereço do banco de dados MySQL.
        // localhost significa que o banco está no próprio computador.
        // 3306 é a porta padrão do MySQL.
        // empresa_a é o nome do banco de dados.
        String url = "jdbc:mysql://localhost:3306/empresa_a";

        // Nome do usuário utilizado para acessar o banco.
        String usuario = "root";

        // Senha utilizada para acessar o banco.
        String senha = "root";

        // Tenta estabelecer uma conexão com o banco de dados.
        // O try-with-resources fecha a conexão automaticamente ao terminar.
        try (Connection conexao = DriverManager.getConnection(url, usuario, senha)) {

            // Se a conexão funcionar, mostra uma mensagem de sucesso
            // junto com o nome do banco de dados conectado.
            System.out.println("Conectado ao banco " + conexao.getCatalog() + "!");

        } catch (SQLException e) {

            // Se acontecer algum erro na conexão,
            // mostra uma mensagem explicando o problema.
            System.out.println("Falha na conexão: " + e.getMessage());
        }
    }
}

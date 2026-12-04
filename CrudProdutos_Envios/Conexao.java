
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Classe responsável por realizar a conexão com o banco de dados MySQL.
public class Conexao {

    // Endereço do banco de dados e nome do banco que será utilizado.
    private static final String URL = "jdbc:mysql://localhost:3306/empresa_a";

    // Usuário utilizado para acessar o banco de dados.
    private static final String USUARIO = "root";

    // Senha utilizada para acessar o banco de dados.
    private static final String SENHA = "root";

    // Método responsável por estabelecer a conexão com o banco de dados.
    public static Connection getConexao() throws SQLException {

        // Utiliza o DriverManager para conectar o Java ao MySQL.
        // Retorna uma conexão que poderá ser utilizada pelas outras classes.
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}

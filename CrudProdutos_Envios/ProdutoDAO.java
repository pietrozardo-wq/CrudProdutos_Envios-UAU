
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Classe responsável por acessar o banco de dados
// e executar operações relacionadas aos produtos.
public class ProdutoDAO {

    // CREATE: cadastra um novo produto no banco de dados.
    public void inserir(Produto p) throws SQLException {

        // Comando SQL para inserir os dados na tabela produto.
        // Os pontos de interrogação serão preenchidos com os valores.
        String sql = "INSERT INTO produto (codigo, descricao, preco, estoque) VALUES (?, ?, ?, ?)";

        // Abre a conexão com o banco e prepara o comando SQL.
        // Os recursos são fechados automaticamente ao terminar.
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Preenche os parâmetros do comando SQL.
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getDescricao());
            ps.setDouble(3, p.getPreco());
            ps.setInt(4, p.getEstoque());

            // Executa o comando de inserção.
            ps.executeUpdate();
        }
    }

    // READ: lista todos os produtos cadastrados.
    public List<Produto> listar() throws SQLException {

        // Cria uma lista vazia para guardar os produtos encontrados.
        List<Produto> lista = new ArrayList<>();

        // Comando SQL para consultar os produtos,
        // organizando os resultados pelo código.
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto ORDER BY codigo";

        // Abre a conexão, prepara e executa a consulta.
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Percorre os resultados enquanto houver registros.
            while (rs.next()) {

                // Cria um objeto Produto com os dados encontrados no banco.
                Produto p = new Produto(
                    rs.getInt("id"),
                    rs.getString("codigo"),
                    rs.getString("descricao"),
                    rs.getDouble("preco"),
                    rs.getInt("estoque")
                );

                // Adiciona o produto à lista.
                lista.add(p);
            }
        }

        // Devolve a lista de produtos encontrados.
        return lista;
    }

    // UPDATE: altera as informações de um produto existente.
    public int atualizar(Produto p) throws SQLException {

        // Atualiza descrição, preço e estoque do produto
        // que possui o ID informado.
        String sql = "UPDATE produto SET descricao = ?, preco = ?, estoque = ? WHERE id = ?";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Preenche os valores que serão atualizados.
            ps.setString(1, p.getDescricao());
            ps.setDouble(2, p.getPreco());
            ps.setInt(3, p.getEstoque());

            // Identifica qual produto será alterado.
            ps.setInt(4, p.getId());

            // Executa a atualização e retorna a quantidade de linhas afetadas.
            return ps.executeUpdate();
        }
    }

    // DELETE: exclui um produto pelo seu ID.
    public int excluir(int id) throws SQLException {

        // Comando SQL para excluir o produto correspondente ao ID.
        String sql = "DELETE FROM produto WHERE id = ?";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Informa qual ID será excluído.
            ps.setInt(1, id);

            // Executa a exclusão e retorna a quantidade de linhas afetadas.
            return ps.executeUpdate();
        }
    }

    // Pesquisa um produto pelo seu código.
    public Produto buscarPorCodigo(String codigo) throws SQLException {

        // Consulta o produto que possui o código informado.
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto WHERE codigo = ?";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Preenche o código que será pesquisado.
            ps.setString(1, codigo);

            // Executa a consulta e recebe os resultados.
            try (ResultSet rs = ps.executeQuery()) {

                // Verifica se encontrou algum produto.
                if (rs.next()) {

                    // Retorna um objeto Produto com os dados encontrados.
                    return new Produto(rs.getInt("id"), rs.getString("codigo"),
                            rs.getString("descricao"), rs.getDouble("preco"), rs.getInt("estoque"));
                }
            }
        }

        // Retorna null caso nenhum produto seja encontrado.
        return null;
    }

    // Lista os produtos que possuem estoque abaixo de um limite.
    public List<Produto> listarEstoqueBaixo(int limite) throws SQLException {

        // Lista que armazenará os produtos encontrados.
        List<Produto> lista = new ArrayList<>();

        // Consulta produtos cujo estoque é menor que o limite informado.
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto "
                + "WHERE estoque < ? ORDER BY estoque ASC";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Define o limite mínimo de estoque para a pesquisa.
            ps.setInt(1, limite);

            // Executa a consulta.
            try (ResultSet rs = ps.executeQuery()) {

                // Percorre os resultados encontrados.
                while (rs.next()) {

                    // Cria um produto e adiciona à lista.
                    lista.add(new Produto(rs.getInt("id"), rs.getString("codigo"),
                            rs.getString("descricao"), rs.getDouble("preco"), rs.getInt("estoque")));
                }
            }
        }

        // Retorna a lista de produtos com estoque baixo.
        return lista;
    }

    // Calcula o valor total dos produtos em estoque.
    public double valorTotalEstoque() throws SQLException {

        // SUM calcula a soma de preço multiplicado pelo estoque de cada produto.
        String sql = "SELECT SUM(preco * estoque) AS total FROM produto";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Verifica se existe resultado e retorna o valor calculado.
            if (rs.next()) return rs.getDouble("total");
        }

        // Retorna zero caso não exista resultado disponível.
        return 0;
    }

    // Pesquisa produtos que contenham determinado trecho na descrição.
    public List<Produto> buscarPorDescricao(String trecho) throws SQLException {

        // Lista que armazenará os produtos encontrados.
        List<Produto> lista = new ArrayList<>();

        // LIKE permite pesquisar partes de uma descrição.
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto "
                + "WHERE descricao LIKE ? ORDER BY codigo";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Os sinais % permitem encontrar o trecho em qualquer posição.
            ps.setString(1, "%" + trecho + "%");

            // Executa a pesquisa.
            try (ResultSet rs = ps.executeQuery()) {

                // Percorre todos os produtos encontrados.
                while (rs.next()) {

                    // Cria cada produto e adiciona à lista.
                    lista.add(new Produto(rs.getInt("id"), rs.getString("codigo"),
                            rs.getString("descricao"), rs.getDouble("preco"), rs.getInt("estoque")));
                }
            }
        }

        // Retorna a lista de resultados.
        return lista;
    }
}

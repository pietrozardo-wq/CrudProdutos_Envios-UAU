
 // Classe que representa um produto no sistema.
public class Produto {

    // Atributos: variáveis que armazenam as informações do produto.
    // Cada atributo corresponde a uma informação da tabela produto.
    private int id;
    private String codigo;
    private String descricao;
    private double preco;
    private int estoque;

    // Construtor: é executado quando um novo objeto Produto é criado.
    // Recebe os dados e coloca cada valor no seu respectivo atributo.
    public Produto(int id, String codigo, String descricao, double preco, int estoque) {
        this.id = id;
        this.codigo = codigo;
        this.descricao = descricao;
        this.preco = preco;
        this.estoque = estoque;
    }

    // GETTERS: métodos utilizados para consultar e retornar os valores dos atributos.

    // Retorna o ID do produto.
    public int getId() {
        return id;
    }

    // Retorna o código do produto.
    public String getCodigo() {
        return codigo;
    }

    // Retorna a descrição do produto.
    public String getDescricao() {
        return descricao;
    }

    // Retorna o preço do produto.
    public double getPreco() {
        return preco;
    }

    // Retorna a quantidade disponível no estoque.
    public int getEstoque() {
        return estoque;
    }

    // SETTERS: métodos utilizados para modificar os valores dos atributos.

    // Altera o ID do produto.
    public void setId(int id) {
        this.id = id;
    }

    // Altera o código do produto.
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    // Altera a descrição do produto.
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    // Altera o preço do produto.
    public void setPreco(double preco) {
        this.preco = preco;
    }

    // Altera a quantidade disponível no estoque.
    public void setEstoque(int estoque) {
        this.estoque = estoque;
    }
}

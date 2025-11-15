import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

public class DB {

    public Connection conn;
    private static Connection con;
    private static String URL1 = "jdbc:mysql://localhost:3306/";
    private static String URL = "jdbc:mysql://localhost:3306/mercearia";
    private static String user = "root";
    private static String password = "";
    static PreparedStatement ps2;
    static ResultSet rs2;
    PreparedStatement ps;
    ResultSet rs;


    public static Connection getConnection(){
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, user, password);
            if (con != null) {
                
                return con;

                
            }else if(con == null){
                System.out.println("Erro de conexao!");
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return null;
    }

    public static boolean conetSemTabela() {
    try {
        // 1. Conectar primeiro sem BD
        Connection tempCon = DriverManager.getConnection(URL1, user, password);
        Statement st = tempCon.createStatement();
        
        // 2. Criar a BD se não existir
        st.executeUpdate("CREATE DATABASE IF NOT EXISTS mercearia");

        st.executeUpdate("USE mercearia");
        
        // 3. Agora conectar dentro da BD
        con = DriverManager.getConnection(URL1 + "mercearia", user, password);

        // 4. Criar tabelas
        if (con != null) {
            criarTabelas(con);
            System.out.println("Criacao e conexao bem sucedidas freeeeeeee!");

            return true;
        } else {
            return false;
        }
    } catch (Exception e) {
        e.printStackTrace(); // 👈 coloca para ver o erro real
        return false;
    }
}


    public DB(){

        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, user, password);
            if (conn != null) {
                System.out.println("Conexao bem sucedida!");
                
            }else if(conn == null){
                System.out.println("Erro de conexao!");
            }
        }catch(Exception e){
            e.printStackTrace();
        }

    }

    public static void criarTabelas(Connection connect){
    try {
        Statement st2 = connect.createStatement();

        // Estabelecimento
        st2.executeUpdate("CREATE TABLE IF NOT EXISTS estabelecimento (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "nome VARCHAR(100) NOT NULL, " +
                "endereco VARCHAR(255) NOT NULL, " +
                "telefone VARCHAR(100) NOT NULL, " +
                "nuit VARCHAR(100) NOT NULL, " +
                "criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
        ") ENGINE=InnoDB");

        // Funcionários
        st2.executeUpdate("CREATE TABLE IF NOT EXISTS funcionarios (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "nome VARCHAR(100) NOT NULL, " +
                "nr_bi VARCHAR(100) NOT NULL, " +
                "telefone VARCHAR(100) UNIQUE NOT NULL, " +
                "email VARCHAR(100) UNIQUE NOT NULL, " +
                "cargo VARCHAR(100) NOT NULL, " +
                "senha VARCHAR(100) NOT NULL, " +
                "data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
        ") ENGINE=InnoDB");

        // Produtos
        st2.executeUpdate("CREATE TABLE IF NOT EXISTS produtos (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "codigo_barras VARCHAR(50) UNIQUE NOT NULL, " +
                "nome VARCHAR(100) NOT NULL, "+
                "quantidade INT NOT NULL, " +
                "valor_compra DECIMAL(10,2) NOT NULL, " +
                "valor_venda DECIMAL(10,2) NOT NULL, " +
                "data_entrada TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "data_atualizacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
        ") ENGINE=InnoDB");

        // Vendas
        st2.executeUpdate("CREATE TABLE IF NOT EXISTS vendas (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " + 
                "funcionario_id INT, " +
                "valor_total DECIMAL(10,2) NOT NULL, " +
                "valor_pago DECIMAL(10,2) NOT NULL, " +
                "troco DECIMAL(10,2) NOT NULL, " +
                "data_venda VARCHAR(100) NOT NULL, " + 
                "FOREIGN KEY (funcionario_id) REFERENCES funcionarios(id)" +
        ") ENGINE=InnoDB");

        // Itens da venda
        st2.executeUpdate("CREATE TABLE IF NOT EXISTS venda_itens (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "venda_id INT, " + 
                "produto_id INT, " +
                "quantidade INT NOT NULL, " +
                "preco_unitario DECIMAL(10,2) NOT NULL, " +
                "subtotal DECIMAL(10,2) NOT NULL, " +
                "FOREIGN KEY (venda_id) REFERENCES vendas(id), " +
                "FOREIGN KEY (produto_id) REFERENCES produtos(id)" +
        ") ENGINE=InnoDB");

        // Sessão
        st2.executeUpdate("CREATE TABLE IF NOT EXISTS session (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "user_id INT, " +
                "nome VARCHAR(100) NOT NULL, " +
                "nivel VARCHAR(100) NOT NULL, " +
                "FOREIGN KEY (user_id) REFERENCES funcionarios(id)" +
        ") ENGINE=InnoDB");
        System.out.println("Tabelas criadas com sucesso!");
    } catch (Exception e) {
        e.printStackTrace();
    }
}


    public void close() {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.out.println("Erro ao fechar: " + e.getMessage());
        }
    }
    
    /* CRUD para produtos
    /* CRUD - Create, Read, Update, Delete
       Produto - codigo_barras, produto, quantidade, valor_compra, valor_venda
    */ 
    
    // Create, Read, Update, Delete e Search
    // O metodo createProduto retorna true se o produto for criado com sucesso, caso contrario retorna false e funciona!
    public boolean createProduto(String codBarras, String nome, int qtd, double valor_compra, double valor_venda){

        try {
            ps = conn.prepareStatement("INSERT INTO produtos (codigo_barras, nome, quantidade, valor_compra, valor_venda) VALUES(?,?,?,?,?)");
            ps.setString(1, codBarras);
            ps.setString(2, nome);
            ps.setInt(3, qtd);
            ps.setDouble(4, valor_compra);
            ps.setDouble(5, valor_venda);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao criar produto: " + e.getMessage());
            return false;
        }
    }

    //o metodo readProduto retorna uma lista de objetos (List<Object[]>) contendo os dados dos produtos e funciona!
    public List<Object[]>  readProduto(){
        List<Object[]> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement("SELECT * FROM produtos");
            rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("codigo_barras"),
                    rs.getString("nome"),
                    rs.getInt("quantidade"),
                    rs.getDouble("valor_compra"),
                    rs.getDouble("valor_venda")
                };
                lista.add(row);
            }
            return lista;
        } catch (SQLException e) {
            System.out.println("Erro ao ler produto: " + e.getMessage());
            return null;
        }
    }

    //o metodo updateProduto retorna true se o produto for atualizado com sucesso, caso contrario retorna false e funciona!
    public boolean updateProduto(int id, String codBarras, String nome, int qtd, double valor_compra, double valor_venda){
        try {
            ps = conn.prepareStatement("UPDATE produtos SET codigo_barras = ?, nome = ?, quantidade = ?, valor_compra = ?, valor_venda = ? WHERE id = ?");
            ps.setString(1, codBarras);
            ps.setString(2, nome);
            ps.setInt(3, qtd);
            ps.setDouble(4, valor_compra);
            ps.setDouble(5, valor_venda);
            ps.setInt(6, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar produto: " + e.getMessage());
            return false;
        }
    }

    //o metodo deleteProduto retorna true se o produto for deletado com sucesso, caso contrario retorna false e funciona!
    public boolean deleteProduto(int id){
        try {
            ps = conn.prepareStatement("DELETE FROM produtos WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao deletar produto: " + e.getMessage());
            return false;
        }
    }

    public void searchProduto(int codBarras){
        try {
            ps = conn.prepareStatement("SELECT * FROM produtos WHERE codigo_barras = ?");
            ps.setInt(1, codBarras);
            rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Código de Barras: " + rs.getInt("codigo_barras"));
                System.out.println("Produto: " + rs.getString("produto"));
                System.out.println("Quantidade: " + rs.getInt("quantidade"));
                System.out.println("Valor de Compra: " + rs.getDouble("valor_compra"));
                System.out.println("Preco: " + rs.getDouble("valor_venda"));
            } else {
                System.out.println("Produto não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar produto: " + e.getMessage());
        }
    }

    public Object[] searchProduto(String produto){
        try {
            ps = conn.prepareStatement("SELECT * FROM produtos WHERE produto = ?");
            ps.setString(1, produto);
            rs = ps.executeQuery();
            if (rs.next()) {
                    Object[] row = {
                        rs.getInt("id"),
                        rs.getString("codigo_barras"),
                        rs.getString("nome"),
                        rs.getInt("quantidade"),
                        rs.getDouble("valor_compra"),
                        rs.getDouble("valor_venda")
                    };
                    return row;
            } else {
                System.out.println("Produto não encontrado.");
                return null;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar produto: " + e.getMessage());
            return null;
        }
    }

    public int getProdutoIdByName(String nome) {
        try {
            ps = conn.prepareStatement("SELECT id FROM produtos WHERE nome = ?");
            ps.setString(1, nome);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            } else {
                return -1; // Produto não encontrado
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar ID do produto: " + e.getMessage());
            return -1;
        }
    }


    //crud para vendas 
    //venda - id, data, total, valor_entregue, troco
    // Create, Read, Update, Delete e Search

    public int createVenda(int id, double total, double valor_entregue, double troco, String data){
        try {
            ps = conn.prepareStatement("INSERT INTO vendas (funcionario_id, valor_total, valor_pago, troco, data_venda) VALUES(?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, id);
            ps.setDouble(2, total);
            ps.setDouble(3, valor_entregue);
            ps.setDouble(4, troco);
            ps.setString(5, data);
            ps.executeUpdate();
            ResultSet generatedKeys = ps.getGeneratedKeys();
            if (generatedKeys.next()) {
                return generatedKeys.getInt(1);
            } else {
                return -1;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao criar venda: " + e.getMessage());
            return -1;
        }
    }
    
    public boolean createItemVenda(int venda_id, int produto_id, int quantidade, double preco_unitario, double subtotal){

        try {
            ps = conn.prepareStatement("INSERT INTO venda_itens (venda_id, produto_id, quantidade, preco_unitario, subtotal) VALUES(?,?,?,?,?)");
            ps.setInt(1, venda_id);
            ps.setInt(2, produto_id);
            ps.setInt(3, quantidade);
            ps.setDouble(4, preco_unitario);
            ps.setDouble(5, subtotal);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao criar item de venda: " + e.getMessage());
            return false;
        }
    }


    //crud para usuarios
    //usuario - id, nome, cargo, telefone, username, password

    public boolean createUsuario(String nome, String no_bi, String telefone, String email, String cargo, String senha){
        try {
            ps = conn.prepareStatement("INSERT INTO funcionarios (nome, nr_bi, telefone, email, cargo, senha) VALUES(?,?,?,?,?,?)");
            ps.setString(1, nome);
            ps.setString(2, no_bi);
            ps.setString(3, telefone);
            ps.setString(4, email);
            ps.setString(5, cargo);
            ps.setString(6,senha);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao criar usuario: " + e.getMessage());
            return false;
        }
    }

    public List<Object[]> readUsuario(){
        List<Object[]> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement("SELECT * FROM funcionarios");
            rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("nr_bi"),
                    rs.getString("cargo"),
                    rs.getString("telefone"),
                    rs.getString("email"),
                    rs.getString("data_criacao")
                };
                lista.add(row);
            }
            return lista;
        } catch (SQLException e) {
            System.out.println("Erro ao ler usuario: " + e.getMessage());
            return null;
        }
    }

    public boolean deleteUsuario(int id){
        try {
            ps = conn.prepareStatement("DELETE FROM funcionarios WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao deletar usuario: " + e.getMessage());
            return false;
        }
    }

    public void searchUsuario(String nome){
        try {
            ps = conn.prepareStatement("SELECT * FROM funcionarios WHERE nome = ?");
            ps.setString(1, nome);
            rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Nome: " + rs.getString("nome"));
                System.out.println("Cargo: " + rs.getString("cargo"));
                System.out.println("Telefone: " + rs.getString("telefone"));
                System.out.println("Email: " + rs.getString("email"));
            } else {
                System.out.println("Usuário não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar usuario: " + e.getMessage());
        }
    }

    public int getUsuarioIdByName(String nome) {
        try {
            ps = conn.prepareStatement("SELECT id FROM funcionarios WHERE nome = ?");
            ps.setString(1, nome);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            } else {
                return -1; // Usuário não encontrado
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar ID do usuário: " + e.getMessage());
            return -1;
        }
    }

    public boolean updateUsuario(int id, String nome, String no_bi, String cargo, String telefone, String email){
        try {
            ps = conn.prepareStatement("UPDATE funcionarios SET nome = ?, bi = ?, cargo = ?, telefone = ?, email =? WHERE id = ?");
            ps.setString(1, nome);
            ps.setString(2, no_bi);
            ps.setString(3, cargo);
            ps.setString(4, telefone);
            ps.setString(5, email);
            ps.setInt(6, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar usuario: " + e.getMessage());
            return false;
        }
    }

    public boolean AdminDAO(String nome, String no_bi, String telefone, String email, String senha){
        try {
            ps = conn.prepareStatement("INSERT INTO funcionarios (nome, nr_bi, telefone, email, cargo, senha) VALUES(?,?,?,?,?,?)");
            ps.setString(1, nome);
            ps.setString(2, no_bi);
            ps.setString(3, telefone);
            ps.setString(4, email);
            ps.setString(5, "ADMIN");
            ps.setString(6,senha);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao criar usuario: " + e.getMessage());
            return false;
        }

    }

    public boolean updateUsuarioSenha(int id, String senha){
        try {
            ps = conn.prepareStatement("UPDATE funcionarios SET senha = ? WHERE id = ?");
            ps.setString(1, senha);
            ps.setInt(2, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar senha do usuario: " + e.getMessage());
            return false;
        }
    }

    public boolean checkBiExists(String bi) {
        try {
            ps = conn.prepareStatement("SELECT * FROM funcionarios WHERE nr_bi = ?");
            ps.setString(1, bi);
            rs = ps.executeQuery();
            return rs.next(); // Retorna true se encontrar um usuário com o bi fornecido
        } catch (SQLException e) {
            System.out.println("Erro ao verificar BI: " + e.getMessage());
            return false;
        }
    }

    public boolean checkEmailExists(String email) {
        try {
            ps = conn.prepareStatement("SELECT * FROM funcionarios WHERE email = ?");
            ps.setString(1, email);
            rs = ps.executeQuery();
            return rs.next(); // Retorna true se encontrar um usuário com o email fornecido
        } catch (SQLException e) {
            System.out.println("Erro ao verificar email: " + e.getMessage());
            return false;
        }
    }

    public boolean autenticarUsuario(String username, String password) {
        try {
            ps = conn.prepareStatement("SELECT * FROM funcionarios WHERE email = ? AND senha = ?");
            ps.setString(1, username);
            ps.setString(2, password);
            rs = ps.executeQuery();
            if (rs.next()) {
                createSession(rs.getInt("id"), rs.getString("nome"), rs.getString("cargo"));
                Session.session(rs.getInt("id"), rs.getString("nome"),rs.getString("nr_bi"),rs.getString("email"), rs.getString("cargo"));
                return true;// Retorna true se encontrar um usuário correspondente
            } else{
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao autenticar usuario: " + e.getMessage());
            return false;
        }
    }

    public boolean verificar(String username, String password){
        try {
            ps = conn.prepareStatement("SELECT * FROM funcionarios WHERE email = ? AND senha = ?");
            ps.setString(1, username);
            ps.setString(2, password);
            rs = ps.executeQuery();
            return rs.next(); // Retorna true se encontrar um usuário correspondente
        } catch (SQLException e) {
            System.out.println("Erro ao verificar usuario: " + e.getMessage());
            return false;
        }
    }

    //metodo para criar a sessao e funciona!

    public boolean createSession(int id, String nome, String cargo){

        try{
            ps = conn.prepareStatement("INSERT INTO session (user_id, nome, nivel) VALUES(?,?,?)");
            ps.setInt(1, id);
            ps.setString(2, nome);
            ps.setString(3, cargo);
            ps.executeUpdate();
            return true;
        }catch(Exception e){

            return false;
        }

    }

    public int getIdSession(int id){
        try {
            ps = conn.prepareStatement("SELECT FROM session WHERE user_id = ?");
            ps.setInt(1, id);
            rs =ps.executeQuery();
            if(rs.next()){
               return rs.getInt("id");
            }else{
                return 0;
            }
        } catch (Exception e) {
            return 0;
        }
    }

    public static void deleteSession(int id){
        DB.getConnection();
        try {
            if(id<=0){

                System.out.println("Sessao nao encontrada!");
                
            }else if(id>0){
                ps2 = con.prepareStatement("DELETE FROM session WHERE user_id = ?");
                ps2.setInt(1, id);
                ps2.executeUpdate();
                
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    //metodo para retornar o relatorio de vendas diarias (produto, preso_compra, preco_venda, quantidade, Valor_bruto, Capital e lucro) e funciona!
    public List<Object[]> relatorioVendasDiarias(String data){
        
       String sql = "SELECT p.nome, SUM(vi.quantidade) AS qtd, vi.preco_unitario AS preco_venda, p.valor_compra AS preco_compra, " +
             "SUM(vi.subtotal) AS valor_bruto, " +
             "SUM(p.valor_compra * vi.quantidade) AS capital, " +
             "SUM((vi.preco_unitario - p.valor_compra) * vi.quantidade) AS lucro " +
             "FROM venda_itens vi " +
             "JOIN produtos p ON vi.produto_id = p.id " +
             "JOIN vendas v ON vi.venda_id = v.id " +
             "WHERE v.data_venda LIKE ? " +
             "GROUP BY p.id, p.nome, p.valor_compra, vi.preco_unitario " +
             "ORDER BY SUM(vi.quantidade) DESC";

        List<Object[]> lista = new ArrayList<>();
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1,"%" + data + "%");
            rs = ps.executeQuery();
            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, "Nenhum resultado encontrado para a data: " + data);
                return lista; // Retorna lista vazia se não houver resultados
            } else {
                do { //{"Produto", "Quantidade","Preco de Compra","Preco de Venda", "Valor Bruto","Capital","Lucro"};
                    Object[] row = {
                        rs.getString("nome"),
                        rs.getInt("qtd"),
                        rs.getDouble("preco_compra"),
                        rs.getDouble("preco_venda"),
                        rs.getDouble("valor_bruto"),
                        rs.getDouble("capital"),
                        rs.getDouble("lucro")
                    };

                    lista.add(row);
                } while (rs.next());
                
            }
            return lista;
        } catch (SQLException e) {
            System.out.println("Erro ao gerar relatorio de vendas diarias: " + e.getMessage());
            return null;
        }
    }

    //metodo para verificar se ja existe um usuario cadastrado e funciona! 

    public static boolean existeUser(){
        try {
            DB db = new DB();
            String sql = "SELECT COUNT(*) AS total FROM funcionarios";
            PreparedStatement ps = db.conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("total");
                return count > 0;
            }
            db.close();
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean exiteEstabelecimento() {
        String sql = "SELECT COUNT(*) AS total FROM estabelecimento";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int count = rs.getInt("total");
                return count > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public  boolean adicionarEstabelecimento() {
        String sql = "INSERT INTO estabelecimento (nome, endereco, telefone, nuit) VALUES (?, ?, ?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Estabelecimento.getNome());
            ps.setString(2, Estabelecimento.getEndereco());
            ps.setString(3, Estabelecimento.getTelefone());
            ps.setString(4, Estabelecimento.getNuit());
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static Estabelecimento getEstabelecimento() {
        String sql = "SELECT * FROM estabelecimento LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Estabelecimento(
                        rs.getString("nome"),
                        rs.getString("endereco"),
                        rs.getString("telefone"),
                        rs.getString("nuit")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        DB db = new DB();

        db.relatorioVendasDiarias("/10/2025");
    }
               
}


public class Estabelecimento {
    private static String nome;
    private static String endereco;
    private static String telefone;
    private static String nuit;

    public Estabelecimento(String name, String ende, String tel, String no_nuit) {
        nome = name;
        endereco = ende;
        telefone = tel;
        nuit = no_nuit;
    }

    // Getters
    public static String getNome() {
        return nome;
    }

    public static String getEndereco() {
        return endereco;
    }

    public static String getTelefone() {
        return telefone;
    }

    public static String getNuit() {
        return nuit;
    }

    
}

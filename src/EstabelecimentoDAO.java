import java.sql.Connection;
import javax.swing.*;
import java.awt.*;


public class EstabelecimentoDAO extends JFrame {
    private JTextField txtnome, txtEndereco, txtNuit, txtTelefone;
    private JButton btnSalvar;
    private DB db = new DB();
    
    public EstabelecimentoDAO(Connection conn) {
        setTitle("Configuracao inicial do sistema");
        setSize(400,350);
        setLayout(null);
        setIconImage(new ImageIcon(Main.class.getResource("carts.png")).getImage());
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel lblNome = new JLabel("Mercearia: ");
        lblNome.setBounds(30,30,200,25);
        lblNome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblNome);

        txtnome = new JTextField();
        txtnome.setBounds(200, 30, 150, 25);
        txtnome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(txtnome);

        JLabel lblEndereco = new JLabel("Endereco:");
        lblEndereco.setBounds(30, 70, 200, 25);
        lblEndereco.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblEndereco);

        txtEndereco = new JTextField();
        txtEndereco.setBounds(200, 70, 150, 25);
        txtEndereco.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(txtEndereco);

        JLabel lblNuit = new JLabel("NUIT:");
        lblNuit.setBounds(30, 110, 200, 25);
        lblNuit.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblNuit);

        txtNuit = new JTextField();
        txtNuit.setBounds(200, 110, 150, 25);
        txtNuit.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(txtNuit);

        JLabel lbltel = new JLabel("Telefone: ");
        lbltel.setBounds(30,160,200,25);
        lbltel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lbltel);
        
        txtTelefone = new JTextField();
        txtTelefone.setBounds(200,160, 150,25);
        txtTelefone.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(txtTelefone);

        btnSalvar = new JButton("Salvar e sair");
        btnSalvar.setBounds(100, 230, 200, 30);
        btnSalvar.addActionListener(e -> {
            String nome = txtnome.getText();
            String endereco = txtEndereco.getText();
            String tel = txtTelefone.getText();
            String nuit =  txtNuit.getText();

            if (nome.isEmpty() || endereco.isEmpty() || tel.isEmpty() || nuit.isEmpty()) {
                JOptionPane.showConfirmDialog(null, "Preencha todos os campos!");
                return;
            }

            new Estabelecimento(nome, endereco, tel, nuit);
            if (db.adicionarEstabelecimento()) {
                
                JOptionPane.showMessageDialog(null, "Primeira vez que o sistema esta a ser usado, por favor configure o estabelecimento."); 
                System.exit(0);
            }

        });
        add(btnSalvar);

        setVisible(true);
    }
}

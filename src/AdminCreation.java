import javax.swing.*;
import java.awt.*;

public class AdminCreation extends JFrame{
    private JLabel jtitulto;
    private JLabel nome;
    private JLabel nr_bi;
    private JLabel telefone;
    private JLabel email;
    private JTextField txtNome;
    private JTextField txtNr_bi;
    private JTextField txtTelefone;
    private JTextField txtEmail;
    private JLabel senha;
    private JPasswordField txtSenha;
    private JButton btnAdicionar;
    public DB db;

    public AdminCreation(){
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setBounds(800, 100, 400, 500);
        setBackground(Color.WHITE);
        setResizable(false);
        setTitle("Conta de Administrador");
        setIconImage(new ImageIcon(Main.class.getResource("carts.png")).getImage());

        jtitulto = new JLabel("Cria conta");
        jtitulto.setBounds(150, 10, 150, 40);
        jtitulto.setFont(new Font("Segoe UI", Font.BOLD, 20));
        jtitulto.setForeground(new Color(70, 130, 180));
        

        nome = new JLabel("Nome: ");
        nome.setBounds(40, 70, 80, 40);
        nome.setFont(new Font("Segoe UI", Font.BOLD, 18));

        txtNome = new JTextField();
        txtNome.setBounds(130, 70, 200, 40);
        txtNome.setFont(new Font("Segoe UI", Font.BOLD, 18));

        nr_bi = new JLabel("No B.I: ");
        nr_bi.setBounds(40,120,80, 40);
        nr_bi.setFont(new Font("Segoe UI", Font.BOLD, 18));

        txtNr_bi = new JTextField();
        txtNr_bi.setBounds(130,120,200,40);
        txtNr_bi.setFont(new Font("Segoe UI", Font.BOLD, 18));

        telefone = new JLabel("Telefone");
        telefone.setBounds(40, 170, 80,40);
        telefone.setFont(new Font("Segoe UI", Font.BOLD, 18));

        txtTelefone = new JTextField();
        txtTelefone.setBounds(130,170,200,40);
        txtTelefone.setFont(new Font("Segoe UI", Font.BOLD, 18));

        email = new JLabel("Email");
        email.setBounds(40,220, 80,40);
        email.setFont(new Font("Segoe UI", Font.BOLD, 18));

        txtEmail = new JTextField();
        txtEmail.setBounds(130,220,200,40);
        txtEmail.setFont(new Font("Segoe UI", Font.BOLD, 18));

        senha = new JLabel("Senha");
        senha.setBounds(40,270,80,40);  
        senha.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        txtSenha = new JPasswordField();
        txtSenha.setBounds(130,270,200,40);
        txtSenha.setFont(new Font("Segoe UI", Font.BOLD, 18));

        btnAdicionar = new JButton("Salvar");
        btnAdicionar.setBounds(40, 350, 290, 40);
        btnAdicionar.setBackground(new Color(70, 130, 180));
        btnAdicionar.setForeground(Color.WHITE);
        btnAdicionar.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnAdicionar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdicionar.addActionListener(e -> {
            String nome = txtNome.getText();
            String nr_bi = txtNr_bi.getText();
            String telefone = txtTelefone.getText();
            String email = txtEmail.getText();
            String senha = new String(txtSenha.getPassword());
            db = new DB();

            if (nome.isEmpty() || nr_bi.isEmpty() || telefone.isEmpty() || email.isEmpty() || senha.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor, preencha todos os campos.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean sucesso = db.AdminDAO(nome, nr_bi, telefone, email, senha);
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Administrador adicionado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new LoginFrame();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao adicionar administrador. Tente novamente.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(jtitulto);
        add(nome);
        add(txtNome);
        add(nr_bi);
        add(txtNr_bi);
        add(telefone);
        add(txtTelefone);
        add(email);
        add(txtEmail);
        add(senha);
        add(txtSenha);
        add(btnAdicionar);

        setVisible(true);
    }

}

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    JTextField txtUsuario;
    JPasswordField txtSenha;
    JButton btnLogin, btnCadastro;

    public LoginFrame() {
        setTitle("Login - Mercearia");
        setSize(450, 300);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(new ImageIcon(Main.class.getResource("carts.png")).getImage());
        getContentPane().setBackground(new Color(135, 206, 235)); // Azul do céu
        setResizable(false);
        setLocationRelativeTo(null);
        JLabel lblTitulo = new JLabel("Login", SwingConstants.CENTER);
        lblTitulo.setBounds(50, 20, 300, 30);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        add(lblTitulo);

        JLabel lblUsuario = new JLabel("Email:");
        lblUsuario.setBounds(50, 70, 80, 25);
        add(lblUsuario);

        txtUsuario = new JTextField();
        txtUsuario.setBounds(130, 70, 200, 25);
        add(txtUsuario);

        JLabel lblSenha = new JLabel("Senha:");
        lblSenha.setBounds(50, 110, 80, 25);
        add(lblSenha);

        txtSenha = new JPasswordField();
        txtSenha.setBounds(130, 110, 200, 25);
        add(txtSenha);

        btnLogin = new JButton("Entrar");
        btnLogin.setBounds(130, 150, 200, 30);
        btnLogin.setBackground(new Color(70, 130, 180)); // Azul aço
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(btnLogin);


        // Ação do Login
        btnLogin.addActionListener(e -> {
            String usuario = txtUsuario.getText();
            String senha = new String(txtSenha.getPassword());
            DB db = new DB();

            // validação
            if (db.autenticarUsuario(usuario, senha)) {
                DB.getEstabelecimento();
                if (Session.getNivel().equals("CAIXA")) {
                    new DashboardFrame(Session.getNivel());
                    dispose();
                }else if (Session.getNivel().equals("GERENTE")) {
                    new DashboardFrame(Session.getNivel());
                    dispose();
                }else if (Session.getNivel().equals("ADMIN")) {
                    new DashboardFrame(Session.getNivel());
                    dispose();
                }
            }else {
                JOptionPane.showMessageDialog(this, "Usuário ou senha inválidos");
            }
        });

        setVisible(true);
    }
    public static void main(String[] args) {
        new LoginFrame();
    }
}


import javax.swing.*;
import java.awt.*;

public class Perfil extends JPanel{
    
    private JLabel lblTitulo;
    private JLabel lblNome;
    private JLabel lblNr_bi;
    private JLabel lblTelefone;
    private JLabel lblEmail;
    private JLabel lblSenha;
    private JLabel newSenha;
    private JTextField txtNome;
    private JTextField txtNr_bi;
    private JTextField txtTelefone;
    private JTextField txtEmail;
    private JPasswordField txtSenha;
    private JPasswordField newTxtSenha;
    private JButton btnAtualizar;

    public Perfil(){
        setLayout(null);
        setBounds(0,0,620, 600);
        setBackground(Color.WHITE);
        
        lblTitulo = new JLabel("Meu Perfil");
        lblTitulo.setBounds(220, 10, 200, 40);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(70, 130, 180));
        add(lblTitulo);

        lblNome = new JLabel("Nome: ");
        lblNome.setBounds(100, 70, 80, 40);
        lblNome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblNome);

        txtNome = new JTextField(Session.getName());
        txtNome.setBounds(230, 70, 300, 40);
        txtNome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtNome.setEditable(false);
        add(txtNome);

        lblNr_bi = new JLabel("No B.I: ");
        lblNr_bi.setBounds(100,120,80, 40);
        lblNr_bi.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblNr_bi);

        txtNr_bi = new JTextField();
        txtNr_bi.setBounds(230,120,300,40);
        txtNr_bi.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtNr_bi.setEditable(false);
        add(txtNr_bi);

        lblTelefone = new JLabel("Telefone:");
        lblTelefone.setBounds(100, 170, 80,40);
        lblTelefone.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblTelefone);

        txtTelefone = new JTextField();
        txtTelefone.setBounds(230,170,300,40);
        txtTelefone.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtTelefone.setEditable(false);
        add(txtTelefone);

        lblEmail = new JLabel("Email:");
        lblEmail.setBounds(100,220, 80,40);
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(230,220,300,40);
        txtEmail.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtEmail.setEditable(false);
        add(txtEmail);

        lblSenha = new JLabel("Senha Atual:");
        lblSenha.setBounds(100, 270, 120,40);
        lblSenha.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblSenha);

        txtSenha = new JPasswordField();
        txtSenha.setBounds(230,270,300,40);
        txtSenha.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(txtSenha);

        newSenha = new JLabel("Nova Senha:");
        newSenha.setBounds(100,320,120,40);
        newSenha.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(newSenha);

        newTxtSenha = new JPasswordField();
        newTxtSenha.setBounds(230,320,300,40);
        newTxtSenha.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(newTxtSenha);

        btnAtualizar = new JButton("Atualizar senha");
        btnAtualizar.setBounds(100, 430, 400, 40);
        btnAtualizar.setBackground(new Color(70, 130, 180));
        btnAtualizar.setForeground(Color.WHITE);
        btnAtualizar.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnAtualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAtualizar.addActionListener(e -> {
            String senhaAtual = new String(txtSenha.getPassword());
            String novaSenha = new String(newTxtSenha.getPassword());

            if(senhaAtual.isEmpty() || novaSenha.isEmpty()){
                JOptionPane.showMessageDialog(this, "Por favor, preencha todos os campos.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            DB db = new DB();
            if(db.autenticarUsuario(Session.getEmail(), senhaAtual)){
                if(db.updateUsuarioSenha(Session.getId(), novaSenha)){
                    JOptionPane.showMessageDialog(this, "Senha atualizada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                    txtSenha.setText("");
                    newTxtSenha.setText("");
                }else{
                    JOptionPane.showMessageDialog(this, "Erro ao atualizar a senha. Tente novamente.", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }else{
                JOptionPane.showMessageDialog(this, "Senha atual incorreta.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
        add(btnAtualizar);

    }
}

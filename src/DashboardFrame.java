import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    JPanel painelPrincipal; // Onde vai trocar os conteúdos

    public DashboardFrame(String nivel) {
        setTitle("Dashboard - Gestao de Mercearia");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(new ImageIcon(Main.class.getResource("carts.png")).getImage());
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(null);

        // MENU LATERAL COM DEGRADÊ
        JPanel menu = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color cor1 = new Color(70, 130, 180);
                Color cor2 = new Color(135, 206, 235);
                GradientPaint grad = new GradientPaint(0, 0, cor1, 0, getHeight(), cor2);
                g2d.setPaint(grad);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        menu.setLayout(null);
        menu.setBounds(0, 0, 180, 1100);
        add(menu);

        JLabel lblTituloMenu = new JLabel("Menu", SwingConstants.CENTER);
        lblTituloMenu.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTituloMenu.setForeground(Color.WHITE);
        lblTituloMenu.setBounds(0, 20, 180, 30);
        menu.add(lblTituloMenu);

        // Botões do menu
        JButton btnRegStock = criarBotaoMenu("Registrar Stock");
        btnRegStock.setBounds(15, 70, 150, 40);
        menu.add(btnRegStock);

        JButton btnVenderStock = criarBotaoMenu("Vender Stock");
        btnVenderStock.setBounds(15, 120, 150, 40);
        menu.add(btnVenderStock);

        JButton btnVerStock = criarBotaoMenu("Ver Stock");
        btnVerStock.setBounds(15, 170, 150, 40);
        menu.add(btnVerStock);

        JButton btnUsers = criarBotaoMenu("Funcionarios");
        btnUsers.setBounds(15, 220, 150, 40);
        menu.add(btnUsers);

        
        JButton btnRelatorios = criarBotaoMenu("Relatorio Diario");
        btnRelatorios.setBounds(15, 270, 150, 40);
        menu.add(btnRelatorios);

        JButton btnRelatorioMes = criarBotaoMenu("Relatorio Mensal");
        btnRelatorioMes.setBounds(15,320,150, 40);
        menu.add(btnRelatorioMes);

        JButton btnRelatorioAno = criarBotaoMenu("Relatorio Anual");
        btnRelatorioAno.setBounds(15,370,150,40);
        menu.add(btnRelatorioAno);

        JButton btnPerfil = criarBotaoMenu("Meu Perfil");
        btnPerfil.setBounds(15, 420, 150, 40);
        menu.add(btnPerfil);

        JButton btnSair = criarBotaoMenu("Sair");
        btnSair.setBounds(15, 470, 150, 40);
        menu.add(btnSair);

        if (nivel.equals("CAIXA")) {
            btnRelatorios.setEnabled(false);
            btnRelatorioAno.setEnabled(false);
            btnRelatorioMes.setEnabled(false);
            btnUsers.setEnabled(false);
        }else if(nivel.equals("GERENTE")){
            btnUsers.setEnabled(false);
        }

        // PAINEL PRINCIPAL
        painelPrincipal = new JPanel();
        painelPrincipal.setBounds(180, 0, 1800, 1100);
        painelPrincipal.setBackground(Color.WHITE);
        painelPrincipal.setLayout(null);
        add(painelPrincipal);

        JLabel lblTitulo = new JLabel("Bem-vindo, " + nivel, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setBounds(0, 20, 620, 30);
        painelPrincipal.add(lblTitulo);

        // Eventos
        btnRegStock.addActionListener(e -> mostrarPainel(new RegistarStockPanel()));
        btnVenderStock.addActionListener(e -> mostrarPainel(new VenderStockPanel()));
        btnUsers.addActionListener(e -> mostrarPainel(new UserPanel()));
        btnVerStock.addActionListener(e -> mostrarPainel(new VerStockPanel()));
        btnRelatorios.addActionListener(e -> mostrarPainel(new RelatorioDia()));
        btnRelatorioMes.addActionListener(e-> mostrarPainel(new RelatorioMes()));
        btnRelatorioAno.addActionListener(e-> mostrarPainel(new RelatorioAno()));
        btnPerfil.addActionListener(e -> mostrarPainel(new Perfil()));
        btnSair.addActionListener(e -> {
            Session.deleteSession();
            new LoginFrame();
            dispose();
        });

        setVisible(true);
    }

    // Método para trocar conteúdo
    private void mostrarPainel(JPanel novoPainel) {
        painelPrincipal.removeAll();
        painelPrincipal.add(novoPainel);
        painelPrincipal.repaint();
        painelPrincipal.revalidate();
    }

    // Criar botões estilizados do menu
    private JButton criarBotaoMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(70, 130, 180));
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Arredondado
        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));

        // Efeito hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(100, 149, 237));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(70, 130, 180));
            }
        });

        return btn;
    }
}

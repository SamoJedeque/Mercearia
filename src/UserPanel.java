import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.awt.*;

public class UserPanel extends JPanel {
    private JTable tabela;
    private DefaultTableModel modelo;
    private JButton btnAtualizar;
    private JLabel lblRegistar;
    private JLabel nome;
    private JLabel nr_bi;
    private JLabel cargo;
    private JLabel telefone;
    private JLabel email;
    private JTextField txtNome;
    private JTextField txtNr_bi;
    private JComboBox<String> jcCargo;
    private JTextField txtTelefone;
    private JTextField txtEmail;
    private JButton btnAdicionar;
    private JButton btnRemover;
    private JButton btnPesquisar;
    private JTextField txtPesquisar;
    private JLabel lblPesquisar;
    private DB db = new DB();


    public UserPanel() {
        setLayout(null);
        setBounds(0, 0, 1800, 1100);
        setBackground(Color.WHITE);

        JLabel titulo = new JLabel("Lista de Funcionarios");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBounds(20, 10, 300, 30);
        add(titulo);

        lblRegistar = new JLabel("Registar novo funcionario");
        lblRegistar.setFont(new Font("Arial", Font.BOLD, 16));
        lblRegistar.setBounds(1150, 10, 300, 30);
        add(lblRegistar);

        nome = new JLabel("Nome:");
        nome.setBounds(1150, 120, 100, 25);
        add(nome);

        txtNome = new JTextField();
        txtNome.setBounds(1250, 120, 200, 25);
        add(txtNome);

        nr_bi = new JLabel("No BI:");
        nr_bi.setBounds(1150, 160, 100, 25);
        add(nr_bi);

        txtNr_bi = new JTextField();
        txtNr_bi.setBounds(1250, 160, 200, 25);
        add(txtNr_bi);

        cargo = new JLabel("Cargo:");
        cargo.setBounds(1150, 200, 100, 25);
        add(cargo);

        jcCargo = new JComboBox<String>(new String[]{"GERENTE", "CAIXA"});
        jcCargo.setBounds(1250, 200, 200, 25);
        add(jcCargo);

        telefone = new JLabel("Telefone:");
        telefone.setBounds(1150, 240, 100, 25);
        add(telefone);

        txtTelefone = new JTextField();
        txtTelefone.setBounds(1250, 240, 200, 25);
        add(txtTelefone);

        email = new JLabel("Email:");
        email.setBounds(1150, 280, 100, 25);
        add(email);

        txtEmail = new JTextField();
        txtEmail.setBounds(1250, 280, 200, 25);
        add(txtEmail);

        btnAdicionar = new JButton("Adicionar");
        btnAdicionar.setBounds(1250, 320, 100, 25);
        btnAdicionar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdicionar.setBackground(new Color(70, 130, 180));
        btnAdicionar.setForeground(Color.WHITE);
        btnAdicionar.addActionListener(e-> {
            String nome = txtNome.getText();
            String nr_bi = txtNr_bi.getText();
            String cargo = jcCargo.getSelectedItem().toString();
            String telefone = txtTelefone.getText();
            String email = txtEmail.getText();
            String senha ="tuasenha";
            if (nome.isEmpty() || nr_bi.isEmpty() || cargo.isEmpty() || telefone.isEmpty() || !emailValido(email)) {
                JOptionPane.showMessageDialog(this, "Por favor, preencha todos os campos.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (db.createUsuario(nome, nr_bi, telefone, email, cargo,senha)) {
                JOptionPane.showMessageDialog(this, "Funcionario adicionado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarDados();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao adicionar funcionario.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            txtNome.setText("");
            txtNr_bi.setText("");
            jcCargo.setSelectedIndex(0);
            txtTelefone.setText("");
            txtEmail.setText("");

            synchronized(this){
                notifyAll();
            }
        });

    
        add(btnAdicionar);


        lblPesquisar = new JLabel("Pesquisar:");
        lblPesquisar.setBounds(20, 50, 100, 25);
        add(lblPesquisar);
        txtPesquisar = new JTextField();
        txtPesquisar.setBounds(100, 50, 200, 25);
        // Pesquisa enquanto escreve
        txtPesquisar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                pesquisarTabela(txtPesquisar.getText());
            }
        });
        txtPesquisar.setToolTipText("Pesquisar por nome, BI, cargo, telefone ou email");
        add(txtPesquisar);

        btnPesquisar = new JButton("Pesquisar");
        btnPesquisar.setBounds(320, 50, 100, 25);
        btnPesquisar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPesquisar.setBackground(new Color(70, 130, 180));
        btnPesquisar.setForeground(Color.WHITE);
        btnPesquisar.addActionListener(e -> {
            String searchTerm = txtPesquisar.getText().toLowerCase();
            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modelo);
            tabela.setRowSorter(sorter);

            if (searchTerm.trim().length() == 0) {

                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + searchTerm));
            }
        });
        add(btnPesquisar);
        

        // Cabeçalhos da tabela
         String[] colunas = {"ID", "Nome", "No B.I", "Cargo", "Telefone","email", "Data de Registo"};
        modelo = new DefaultTableModel(colunas, 0);

        // Criar tabela
        tabela = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBounds(20, 120, 1120, 600);
        add(scroll);

        // Botão de atualizar
        btnAtualizar = new JButton("Atualizar");
        btnAtualizar.setBounds(20, 730, 100, 25);
        btnAtualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAtualizar.setBackground(new Color(70, 130, 180));
        btnAtualizar.setForeground(Color.WHITE);
        btnAtualizar.addActionListener(e -> {

            int selectedRow = tabela.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tabela.convertRowIndexToModel(selectedRow);
                int id = Integer.parseInt(modelo.getValueAt(modelRow, 0).toString());

                String nome = (String) modelo.getValueAt(modelRow, 1).toString();
                String nr_bi = (String) modelo.getValueAt(modelRow, 2).toString();
                String cargo = (String) modelo.getValueAt(modelRow, 3).toString();
                String telefone = (String) modelo.getValueAt(modelRow, 4).toString();
                String email = (String) modelo.getValueAt(modelRow, 5).toString();

                if (db.updateUsuario(id, nome, nr_bi, cargo, telefone, email)) {
                    JOptionPane.showMessageDialog(this, "Funcionario atualizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                    carregarDados();
                    tabela.clearSelection();
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao atualizar funcionario.", "Erro", JOptionPane.ERROR_MESSAGE);
                    tabela.clearSelection();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Por favor, selecione um funcionario para atualizar.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
        add(btnAtualizar);

        btnRemover = new JButton("Remover");
        btnRemover.setBounds(140, 730, 100, 25);
        btnRemover.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRemover.setBackground(new Color(70, 130, 180));
        btnRemover.setForeground(Color.WHITE);
        btnRemover.addActionListener(e -> {
            int selectedRow = tabela.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tabela.convertRowIndexToModel(selectedRow);
                int id = (int) modelo.getValueAt(modelRow, 0);

                int confirm = JOptionPane.showConfirmDialog(this, "Tem certeza que deseja remover este funcionario?", "Confirmar Remocao", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (db.deleteUsuario(id)) {
                        JOptionPane.showMessageDialog(this, "Funcionario removido com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                        carregarDados();
                    } else {
                        JOptionPane.showMessageDialog(this, "Erro ao remover funcionario.", "Erro", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Por favor, selecione um funcionario para remover.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
        add(btnRemover);

        carregarDados();
    }

    private void carregarDados() {
        modelo.setRowCount(0);

        for (Object[] row : db.readUsuario()) {
            modelo.addRow(row);
        }
    }  
   

    //veificar se o email é valido
    private boolean emailValido(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        if(email.isEmpty() || email.matches(emailRegex) == false) {
            JOptionPane.showMessageDialog(this, "Por favor, insira um email valido.", "Erro", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    //metodo para fazer pesquisa na tabela enquanto escreve
    private void pesquisarTabela(String searchTerm) {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modelo);
        tabela.setRowSorter(sorter);
        if (searchTerm.trim().length() == 0) {
            sorter.setRowFilter(null);
            
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + searchTerm));
            
        }
    }
}


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RegistarStockPanel extends JPanel {
    private JTable tabela;
    private DefaultTableModel modelo;
    private JButton btnRemover;
    private JButton btnAtualizar;
    private DB db = new DB();
    private String[] colunas = {"ID", "Codigo", "Produto", "Quantidade", "Preco de Compra em MZN", "Preco de venda/Und. em MZN"};

    public RegistarStockPanel() {
        setLayout(null);
        setBounds(0, 0, 1800, 1100);
        setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Registrar Stock");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setAlignmentX(CENTER_ALIGNMENT);
        lblTitulo.setBounds(20, 20, 300, 30);
        add(lblTitulo);

        modelo = new DefaultTableModel(colunas, 0);

        // Criar tabela
        tabela = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBounds(460, 60, 1200, 750);
        scroll.setFont(new Font("Segoe UI", Font.BOLD, 24));
        add(scroll);

        // Botões
        btnAtualizar = new JButton("Atualizar produto");
        btnAtualizar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAtualizar.setBackground(new Color(141, 202, 116));
        btnAtualizar.setForeground(Color.GREEN);
        btnAtualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAtualizar.setBounds(460, 830, 200, 40);
        btnAtualizar.addActionListener(e -> {
            int selectedRow = tabela.getSelectedRow();

            try {

                if (tabela.getSelectedRow() == -1) {
                    JOptionPane.showMessageDialog(this, "Selecione um produto para atualizar.");
                    return;
                
                 }else if(tabela.getSelectedRow()!= -1){
                
                    int id = (int) modelo.getValueAt(selectedRow, 0);
                    String codigo = (String) modelo.getValueAt(selectedRow, 1);
                    String nome = (String) modelo.getValueAt(selectedRow, 2);
                    int qtd = Integer.parseInt(modelo.getValueAt(selectedRow, 3).toString());
                    double compra = Double.parseDouble(modelo.getValueAt(selectedRow, 4).toString());
                    double venda = Double.parseDouble(modelo.getValueAt(selectedRow, 5).toString());

                    if (db.updateProduto(id, codigo, nome, qtd, compra, venda)) {
                        JOptionPane.showMessageDialog(this, "Produto atualizado com sucesso!");
                        tabela.clearSelection();
                        //nitifica a thread para continuar
                        synchronized(this){
                            notify();
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "Erro ao atualizar produto.");
                    
                    }
                }
            } catch (Exception ex) {
                // Tratar exceção caso os tipos de dados estejam incorretos
                JOptionPane.showMessageDialog(this, "Erro ao atualizar produto. Verifique os dados inseridos.");
                ex.printStackTrace();
            }  
            
        });
        add(btnAtualizar);

        btnRemover = new JButton("Remover Produto");
        btnRemover.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRemover.setBackground(new Color(235, 117, 118));
        btnRemover.setForeground(Color.WHITE);
        btnRemover.setBounds(670, 830, 200, 40);
        btnRemover.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRemover.addActionListener(e -> {
            int selectedRow = tabela.getSelectedRow();
            if (selectedRow != -1) {
                int id = (int) modelo.getValueAt(selectedRow, 0);
                if (db.deleteProduto(id)) {
                    modelo.removeRow(selectedRow);
                    JOptionPane.showMessageDialog(this, "Produto removido com sucesso!");
                    tabela.clearSelection();
                    //nitifica a thread para continuar
                    synchronized(this){
                        notify();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao remover produto.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Selecione um produto para remover.");
            }
        });
        add(btnRemover);

        teste();
    }


    private void teste(){

        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);

        // Labels e TextFields
        JLabel lblCodigo = new JLabel("Codigo de Barras:");
        lblCodigo.setFont(labelFont);
        lblCodigo.setBounds(30, 60, 150, 30);
        JTextField txtCodigo = new JTextField();
        txtCodigo.setBounds(200, 60, 250, 30);

        JLabel lblNome = new JLabel("Nome do Produto:");
        lblNome.setFont(labelFont);
        lblNome.setBounds(30, 100, 150, 30);
        JTextField txtNome = new JTextField();
        txtNome.setBounds(200, 100, 250, 30);

        JLabel lblQtd = new JLabel("Quantidade:");
        lblQtd.setFont(labelFont);
        lblQtd.setBounds(30, 140, 150, 30);
        JTextField txtQtd = new JTextField();
        txtQtd.setBounds(200, 140, 250, 30);

        JLabel lblCompra = new JLabel("Valor de Compra:");
        lblCompra.setFont(labelFont);
        lblCompra.setBounds(30, 180, 150, 30);
        JTextField txtCompra = new JTextField();
        txtCompra.setBounds(200, 180, 250, 30);

        JLabel lblVenda = new JLabel("Valor de Venda:");
        lblVenda.setFont(labelFont);
        lblVenda.setBounds(30, 230, 150, 30);
        JTextField txtVenda = new JTextField();
        txtVenda.setBounds(200, 230, 250, 30);

        // Botão Salvar
        JButton btnSalvar = new JButton("Salvar Produto");
        btnSalvar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSalvar.setBackground(new Color(70, 130, 180));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFocusPainted(false);
        btnSalvar.setBounds(150, 280, 200, 40);

        // Ação do botão (por enquanto só mostra no console)
        btnSalvar.addActionListener(e -> {

            if (txtCodigo.getText().equals("") || txtNome.getText().equals("") || 
            txtQtd.getText().equals("") || txtCompra.getText().equals("") || txtVenda.getText().equals("")) {
                JOptionPane.showConfirmDialog(this, "Preencha todos os campos vazios!!");
            }else{
                String codigo = txtCodigo.getText();
                String nome = txtNome.getText();
                int qtd = Integer.parseInt(txtQtd.getText());
                double compra = Double.parseDouble(txtCompra.getText());
                double venda = Double.parseDouble(txtVenda.getText());

                
                if (db.createProduto(codigo, nome, qtd, compra, venda)) {
                    txtCodigo.setText(""); txtNome.setText(""); txtQtd.setText("");
                    txtCompra.setText(""); txtVenda.setText("");
                    
                    JOptionPane.showMessageDialog(this, "Produto salvo com sucesso!");  
                }else{
                    JOptionPane.showMessageDialog(this, "Erro ao salvar produto!");
                }
            }
        }); 

        // Adiciona ao painel
        add(lblCodigo); add(txtCodigo);
        add(lblNome);   add(txtNome);
        add(lblQtd);    add(txtQtd);
        add(lblCompra); add(txtCompra);
        add(lblVenda);  add(txtVenda);
        add(btnSalvar);

        atualizarTabela();

        Thread thread = new Thread(() -> {
            while (true) {
                try {
                    synchronized(this){
                        if (tabela.getSelectedRow() != -1) {
                            btnAtualizar.setEnabled(true);
                            btnRemover.setEnabled(true);
                            wait();
                        } else {
                            btnAtualizar.setEnabled(false);
                            btnRemover.setEnabled(false);
                            SwingUtilities.invokeLater(() -> {
                                atualizarTabela();
                            });
                        }
                    }
                    Thread.sleep(5000); // Espera 5 segundos
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }
        });

        thread.start();
    }


    public void atualizarTabela() {
        if (db.readProduto() == null) {
            return;
            
        }else{
            modelo.setRowCount(0); // Limpa a tabela antes de atualizar
            for(Object[] row : db.readProduto()){
                modelo.addRow(row);
            }
        } 
       
    }
}

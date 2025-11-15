import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;

public class VerStockPanel extends JPanel{
    private JTable tabela;
    private DefaultTableModel modelo;
    private DB db = new DB();
    private JTextField txtPesquisar;
    private JButton btnPesquisar;

    public VerStockPanel(){
        setLayout(null);

        txtPesquisar = new JTextField();
        txtPesquisar.setBounds(20, 60, 200, 30);
        add(txtPesquisar);

        btnPesquisar = new JButton("Pesquisar");
        btnPesquisar.setBounds(230, 60, 120, 30);
        btnPesquisar.addActionListener(e -> pesquisarProduto());
        add(btnPesquisar);
        setBounds(0, 0, 1800, 1100);
        setBackground(Color.WHITE);

        JLabel titulo = new JLabel("Stock");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBounds(20, 10, 300, 30);
        add(titulo);

        //cabeçalho da tabela
        String[] colunas = {"ID", "Codigo", "Produto", "Quantidade", "Preco de Compra em MZN", "Preco de venda/Und. em MZN"};
        modelo = new DefaultTableModel(colunas,0);

        //criar tabela
        tabela = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBounds(20, 50,1200,500);
        add(scroll);


        //Botoes do C.R.U.D
        JButton btnEleminar = new JButton("Eliminar");
        JButton btnAtualizar = new JButton("Atualizar");

        btnEleminar.setBounds(20,570, 120,30);
        btnEleminar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEleminar.setBackground(new Color(220, 20, 60));
        btnEleminar.setForeground(Color.WHITE);
        btnEleminar.addActionListener(e -> {
            int selectedRow = tabela.getSelectedRow();
            if (selectedRow != -1) {
                int id = (int) modelo.getValueAt(selectedRow, 0);
                if (db.deleteProduto(id)) {
                    JOptionPane.showMessageDialog(this, "Produto eliminado com sucesso!");
                    atualizarTabela();
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao eliminar produto.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Selecione um produto para eliminar.");
            }
        });

        btnAtualizar.setBounds(150, 570, 120,30);
        btnAtualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAtualizar.setBackground(new Color(30, 144, 255));
        btnAtualizar.setForeground(Color.WHITE);
        btnAtualizar.addActionListener(e -> {
            int selectedRow = tabela.getSelectedRow();
            if (selectedRow != -1) {
                int id = (int) modelo.getValueAt(selectedRow, 0);
                String codigo = (String) modelo.getValueAt(selectedRow, 1);
                String produto = (String) modelo.getValueAt(selectedRow, 2);
                int quantidade;
                double valorCompra, valorVenda;
                try {
                    quantidade = Integer.parseInt(modelo.getValueAt(selectedRow, 3).toString());
                    valorCompra = Double.parseDouble(modelo.getValueAt(selectedRow, 4).toString());
                    valorVenda = Double.parseDouble(modelo.getValueAt(selectedRow, 5).toString());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Quantidade, Preco de Compra e Preco de Venda devem ser numericos.");
                    return;
                }

                if (db.updateProduto(id,codigo, produto, quantidade, valorCompra, valorVenda)) {
                    JOptionPane.showMessageDialog(this, "Produto atualizado com sucesso!");
                    atualizarTabela();
                    tabela.clearSelection();
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao atualizar produto.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Selecione um produto para atualizar.");
            }
        });
        add(btnAtualizar);
        add(btnEleminar);

        //Carregar dados do banco de dados
        atualizarTabela();
    }

    private void pesquisarProduto() {
        String termoPesquisa = txtPesquisar.getText().trim();
        if (termoPesquisa.isEmpty()) {
            atualizarTabela();
            return;
        }
        Object[] resultados = db.searchProduto(termoPesquisa);
        modelo.setRowCount(0); // Limpa a tabela antes de atualizar
        if (resultados != null) {
            modelo.addRow(resultados);
        }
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

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.*;
import java.awt.event.ActionEvent;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class VenderStockPanel extends JPanel implements Printable {
    private DefaultTableModel modeloCarrinho;
    private JLabel lblTotal, lblDiferenca, lblTroco;
    private JTextField txtValorCliente;
    private JLabel lblCodigo_barra;
    private JLabel lblPreco;
    private JLabel lblQuantidade;
    private JTextField txtProduto = new JTextField();
    private JTextField txtQtd = new JTextField();
    private JTextField txtPreco = new JTextField();
    private LocalDateTime agora = LocalDateTime.now();
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private String dataFormatada = agora.format(formatter);
    private DB db = new DB();
    private Estabelecimento estabelecimento = DB.getEstabelecimento();

    public VenderStockPanel() {
        setLayout(null);
        setBounds(0, 0, 1800, 1100);
        setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Vender Stock");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setBounds(20, 10, 300, 30);
        add(lblTitulo);

        // Tabela do carrinho
        modeloCarrinho = new DefaultTableModel(new Object[]{"Item", "Quantidade", "Preco/MZN", "Subtotal/MZN"}, 0);
        JTable tabelaCarrinho = new JTable(modeloCarrinho);
        JScrollPane scroll = new JScrollPane(tabelaCarrinho);
        scroll.setBounds(20, 50, 1080, 650);
        add(scroll);

        // Campos para adicionar produto
        txtProduto.setFocusTraversalKeysEnabled(getFocusTraversalKeysEnabled());
        txtProduto.setBounds(20,760 , 150, 30);
        add(txtProduto);

        lblCodigo_barra = new JLabel("Codigo de Barras:");
        lblCodigo_barra.setBounds(20, 720, 150, 30);
        add(lblCodigo_barra);

        lblQuantidade = new JLabel("Quantidade:");
        lblQuantidade.setBounds(180, 720, 100, 30);
        add(lblQuantidade);

        
        txtQtd.setBounds(180, 760, 100, 30);
        add(txtQtd);

        lblPreco = new JLabel("Preco:");
        lblPreco.setBounds(290, 720, 100, 30);
        add(lblPreco);
 
        txtPreco.setBounds(290, 760, 100, 30);
        add(txtPreco);

        JButton btnAdicionar = new JButton("Adicionar");
        btnAdicionar.setBounds(400, 760, 110, 30);
        btnAdicionar.setBackground(new Color(70, 130, 180));
        btnAdicionar.setForeground(Color.WHITE);
        btnAdicionar.setFocusPainted(false);
        btnAdicionar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdicionar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    btnAdicionar.doClick();
                }
            }
        });
        add(btnAdicionar);

        JButton btnRemover = new JButton("Remover Item");
        btnRemover.setBounds(520, 760, 130, 30);
        btnRemover.setBackground(new Color(220, 20, 60));
        btnRemover.setForeground(Color.WHITE);
        btnRemover.setFocusPainted(false);
        btnRemover.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRemover.addActionListener(e -> removerItem());
        add(btnRemover);

        // Campos de total e pagamento
        JLabel lblTotalTitulo = new JLabel("Total:");
        lblTotalTitulo.setBounds(20, 320, 50, 30);
        add(lblTotalTitulo);

        lblTotal = new JLabel("0.00");
        lblTotal.setBounds(70, 800, 100, 30);
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        add(lblTotal);

        JLabel lblValorCliente = new JLabel("Valor entregue:");
        lblValorCliente.setBounds(200, 800, 100, 30);
        add(lblValorCliente);

        txtValorCliente = new JTextField();
        txtValorCliente.setBounds(300, 800, 100, 30);
        add(txtValorCliente);

        // Calcular diferença e troco quando digitar valor do cliente
        txtValorCliente.addActionListener(e -> calcularTroco());

        JLabel lblDiferencaTitulo = new JLabel("Diferenca:");
        lblDiferencaTitulo.setBounds(20, 840, 100, 30);
        add(lblDiferencaTitulo);

        lblDiferenca = new JLabel("0.00");
        lblDiferenca.setBounds(100, 840, 100, 30);
        add(lblDiferenca);

        JLabel lblTrocoTitulo = new JLabel("Troco:");
        lblTrocoTitulo.setBounds(200, 840, 100, 30);
        add(lblTrocoTitulo);

        lblTroco = new JLabel("0.00");
        lblTroco.setBounds(260, 840, 100, 30);
        lblTroco.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTroco.setForeground(new Color(0, 128, 0));
        add(lblTroco);

        JButton btnFinalizar = new JButton("Finalizar Venda");
        btnFinalizar.setBounds(20, 880, 200, 30);
        btnFinalizar.setBackground(new Color(0, 128, 0));
        btnFinalizar.setForeground(Color.WHITE);
        btnFinalizar.setFocusPainted(false);
        btnFinalizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(btnFinalizar);

        // Ação para adicionar produto ao carrinho
        btnAdicionar.addActionListener((ActionEvent e) -> {
            String item = txtProduto.getText();
            String qtdStr = txtQtd.getText();
            String precoStr = txtPreco.getText();
            adiciona(item, qtdStr, precoStr);
        });

        // Ação para finalizar venda e atualizar estoque
        btnFinalizar.addActionListener(e -> {
            
            if (modeloCarrinho.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "O carrinho está vazio!");
                return;
            }else{
                int vendaId = db.createVenda(Session.getId(),Double.parseDouble(lblTotal.getText()), 
                                                    Double.parseDouble(txtValorCliente.getText()),
                                                    Double.parseDouble(lblTroco.getText()), dataFormatada);

                for(int i=0; i<modeloCarrinho.getRowCount(); i++){
                    String item = modeloCarrinho.getValueAt(i, 0).toString();
                    int qtd = Integer.parseInt(modeloCarrinho.getValueAt(i, 1).toString());
                    try {
                        db.ps = db.conn.prepareStatement("UPDATE produtos SET quantidade = quantidade - ? WHERE nome = ?");
                        db.ps.setInt(1, qtd);
                        db.ps.setString(2, item);
                        db.ps.executeUpdate();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                    System.out.println("Total: " + lblTotal.getText());
                    System.out.println("Valor Cliente: " + txtValorCliente.getText());
                    System.out.println("Troco: " + lblTroco.getText());
                    

                    System.out.println("Venda ID: " + vendaId);
                     if(vendaId != 0){

                        // Salva os itens da venda
                        db.createItemVenda(vendaId, db.getProdutoIdByName(item), qtd, Double.parseDouble(modeloCarrinho.getValueAt(i, 2).toString().replace(",", ".")),
                         Double.parseDouble(modeloCarrinho.getValueAt(i, 3).toString().replace(",", ".")));
                    }else{
                        JOptionPane.showMessageDialog(this, "Erro ao registrar venda no banco de dados.");
                    }            

                }
            }

            JOptionPane.showMessageDialog(this, "Venda finalizada!\nTroco: " + lblTroco.getText());
            imprimirRecibo();
            modeloCarrinho.setRowCount(0);
            atualizarTotal();
            txtValorCliente.setText("");
            lblDiferenca.setText("0.00");
            lblTroco.setText("0.00");


        });

        SwingUtilities.invokeLater(() -> txtProduto.requestFocusInWindow());

        Thread atualizaThread = new Thread(() -> {
            while (true) {
                try {
                    if (!txtProduto.getText().isEmpty() ) {
                        try {
                            db.ps = db.conn.prepareStatement("SELECT * FROM produtos WHERE codigo_barras = ?");
                            db.ps.setString(1, txtProduto.getText());
                            db.rs = db.ps.executeQuery();
                            if (db.rs.next()) {
                                String nome = db.rs.getString("nome");
                                double preco = db.rs.getDouble("valor_venda");
                                txtPreco.setText(String.valueOf(preco));
                                txtQtd.setText("1");
                                adiciona(nome, txtQtd.getText(), String.valueOf(preco));
                                txtProduto.setText(null);
                                txtQtd.setText(null);
                                txtPreco.setText(null);
                                txtProduto.requestFocus();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                            
                    }
                    Thread.sleep(100); 
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }
        });
        atualizaThread.start();

        Thread calculaThread = new Thread(() -> {
            while (true) {
                try {
                    calcularTroco();
                    Thread.sleep(100); 
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }
        });

        calculaThread.start();
    }

    // Atualiza o total do carrinho
    private void atualizarTotal() {

        double total = 0;
        for (int i = 0; i < modeloCarrinho.getRowCount(); i++) {
            total += Double.parseDouble(modeloCarrinho.getValueAt(i, 3).toString().replace(",", "."));
        }
        lblTotal.setText(formatar(total));
        calcularTroco();

    }

    //calcula a diferenca e o troco
    private void calcularTroco() {

        try {
            double total = Double.parseDouble(lblTotal.getText().replace(",", "."));
            double entregue = Double.parseDouble(txtValorCliente.getText().replace(",", "."));
            double diferenca = entregue - total;

            lblDiferenca.setText(formatar(diferenca));
            lblTroco.setText(diferenca >= 0 ? formatar(diferenca) : "0.00");
        } catch (NumberFormatException ex) {
            lblDiferenca.setText("0.00");
            lblTroco.setText("0.00");
        }

    }

    // Formata valores para duas casas decimais
    private String formatar(double valor) {
        return new DecimalFormat("#0.00").format(valor);
    }
    
    //adiciona item ao carrinho
    private void adiciona(String item, String qtdStr, String precoStr) {

        boolean encontrado = false;
        for (int i = 0; i < modeloCarrinho.getRowCount(); i++) {
            if (modeloCarrinho.getValueAt(i, 0).toString().equals(item)) {
                int qtdExistente = Integer.parseInt(modeloCarrinho.getValueAt(i, 1).toString());
                int novaQtd = qtdExistente + Integer.parseInt(qtdStr);
                double  preco = Double.parseDouble(precoStr.replace(",", "."));
                double novoSubtotal = novaQtd * preco;
                modeloCarrinho.setValueAt(novaQtd, i, 1);
                modeloCarrinho.setValueAt(formatar(novoSubtotal), i, 3);
                encontrado = true;
                atualizarTotal();
                break;
            }
        }
        
        if (item.isEmpty() || qtdStr.isEmpty() || precoStr.isEmpty()) {
            
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }

        try {

            if (!encontrado) {
                
                int qtd = Integer.parseInt(qtdStr);
                double preco = Double.parseDouble(precoStr);
                double subtotal = qtd * preco;

                modeloCarrinho.addRow(new Object[]{item, qtd, formatar(preco), formatar(subtotal)});

                atualizarTotal(); 
            } 

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantidade e preco devem ser numeros!");
        }

    }

    //remove item selecionado do carrinho
    private void removerItem() {
        int selectedRow = -1; // Simulando a seleção de uma linha
        if (selectedRow != -1) {
            modeloCarrinho.removeRow(selectedRow);
            atualizarTotal();
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um item para remover.");
        }
    }  
    
    // metodo para imprimir o recibo
    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex)throws PrinterException{

        if (pageIndex > 0) {
            
            return NO_SUCH_PAGE;
        }

        String texto = gerarReciboTexto();

        g.setFont(new Font("Monospaced", Font.PLAIN, 12));
        int y = 100;
        for(String linha : texto.split("\n")){
            g.drawString(linha, 10, y);
            y+=15;
        }

        return PAGE_EXISTS;
    }

    //metodo para gerar recibo
    private String gerarReciboTexto(){
        StringBuilder sb = new StringBuilder();
        double total = 0;

        sb.append(String.format("\t"+Estabelecimento.getNome()+"\n"));
        sb.append(String.format("\t"+Estabelecimento.getEndereco()+"\n"));
        sb.append(String.format("\tNUIT: "+Estabelecimento.getNuit()+"\n"));
        sb.append(String.format("\tTelefone: "+Estabelecimento.getTelefone()+"\n"));
        sb.append("----------------------------------------------------------------------------------------\n");
        sb.append(String.format("Operador: "+Session.getName())+"\n");
        sb.append(String.format("Data: "+dataFormatada+"\n"));
        sb.append(String.format("%-20s %-10s %-10s %-10s\n", "Produto", "Qtd", "Preco", "Subtotal"));
        sb.append("----------------------------------------------------------------------------------------\n");

        for(int i=0; i<modeloCarrinho.getRowCount(); i++){
            String item = modeloCarrinho.getValueAt(i, 0).toString();
            int qtd = Integer.parseInt(modeloCarrinho.getValueAt(i, 1).toString());
            double preco = Double.parseDouble(modeloCarrinho.getValueAt(i, 2).toString());
            double subtotal = Double.parseDouble(modeloCarrinho.getValueAt(i, 3).toString());

            sb.append(String.format("%-20s %-10d %-10.2f %-10.2f\n", item, qtd, preco, subtotal));
            total += subtotal;
        }

        double valorPago = Double.parseDouble(txtValorCliente.getText());
        double troco = Double.parseDouble(lblTroco.getText());

        sb.append("----------------------------------------------------------------------------------------\n");
        sb.append(String.format("TOTAL: %.2f MZN\n",total));
        sb.append(String.format("PAGO: %.2f MZN\n", valorPago));
        sb.append(String.format("TROCO: %.2f MZN\n",troco));

        return sb.toString();
    }

    //metodo para executar o a impressao do recibo 
    public void imprimirRecibo(){

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        boolean ok = job.printDialog();
        if (ok) {
            try{
                job.print();
            }catch(PrinterException ex){
                ex.printStackTrace();
            }
        }
    } 

}

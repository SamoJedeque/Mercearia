import javax.swing.JButton;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.print.Printable;
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

public class RelatorioDia extends JPanel implements Printable {
    private JFormattedTextField txtData;
    private JButton btnPesquisar;
    private JTable tabela;
    private JScrollPane scrollPane;
    private String colunas[] = {"Produto", "Quantidade","Preco de Compra","Preco de Venda", "Valor Bruto","Capital","Lucro"};
    private DefaultTableModel modelo = new DefaultTableModel(colunas, 0);
    private JLabel lblCapital = new JLabel("Capital: ");
    private JLabel lblLucro = new JLabel("Lucro: ");
    private JLabel txtCaptal = new JLabel("0.0");
    private JLabel txtLucro = new JLabel("0.0");
    private JButton btnImprimir = new JButton("Imprimir Relatorio");
    private DB db = new DB();

    public RelatorioDia() {
        setLayout(null);
        setBounds(0, 0, 1300, 900);
        setBackground(Color.WHITE);
        setBorder(javax.swing.BorderFactory.createTitledBorder("Relatorio de Vendas Diarias"));

        MaskFormatter mascaraData = null;
        try {
            mascaraData = new MaskFormatter("##/##/####");
            mascaraData.setPlaceholderCharacter('_');
        } catch (java.text.ParseException e) {
            e.printStackTrace();
        }

        txtData = new JFormattedTextField(mascaraData);
        txtData.setBounds(100, 50, 200, 25);
        add(txtData);

        btnPesquisar = new JButton("Pesquisar");
        btnPesquisar.setBounds(310, 50, 100, 25);
        add(btnPesquisar);

        tabela = new JTable(modelo);
        scrollPane = new JScrollPane(tabela);
        scrollPane.setBounds(10, 90, 1000, 500);
        add(scrollPane);

        lblCapital.setBounds(10, 600, 100, 25);
        add(lblCapital);
        txtCaptal.setBounds(120, 600, 100, 25);
        add(txtCaptal);
        lblLucro.setBounds(10, 630, 100, 25);
        add(lblLucro);
        txtLucro.setBounds(120, 630, 100, 25);
        add(txtLucro);

        btnImprimir.setBounds(10, 670, 200, 25);
        btnImprimir.setForeground(Color.WHITE);
        btnImprimir.setBackground(new Color(70, 130, 180));
        btnImprimir.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnImprimir.addActionListener(e -> {
            imprimirRecibo();
        }); 
        add(btnImprimir);
        btnPesquisar.addActionListener(e -> {
            carregarDados();
            //db.testarVendas(txtData.getText());
        });
    }

    private void carregarDados() {
        modelo.setRowCount(0); // Limpa a tabela antes de carregar novos dados
        String pesquisa = txtData.getText();
        double totalCapital = 0.0;
        double totalLucro = 0.0;

        try{
            if (pesquisa.contains("_")) { // Verifica se a data está incompleta
                pesquisa = ""; // Se estiver incompleta, define como string vazia para buscar todos os registros
            }else{
                for (Object[] row : db.relatorioVendasDiarias(pesquisa)) {
                    modelo.addRow(row);
                    totalCapital += (double) row[5];
                    totalLucro += (double) row[6];
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        
        txtCaptal.setText(String.format("%.2f", totalCapital));
        txtLucro.setText(String.format("%.2f", totalLucro));
    }

    public String pdfRelatorio(){
        // Implementar a geração do PDF
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("\t"+Estabelecimento.getNome()+"\n"));
        sb.append(String.format("\t"+Estabelecimento.getEndereco()+"\n"));
        sb.append(String.format("\tNUIT: "+Estabelecimento.getNuit()+"\n"));
        sb.append(String.format("\tTelefone: "+Estabelecimento.getTelefone()+"\n"));
        sb.append("Relatorio de Vendas Diarias\n\n");
        sb.append(String.format("Dia: %s\n\n", txtData.getText()));
        sb.append(String.format("%-20s %-10s %-10s %-10s %-10s %-10s %-10s\n", "Produto", "Qtd.", "P_Compra", "P_Venda", "Va_Bruto", "Capital", "Lucro"));

        for (int i = 0; i < modelo.getRowCount(); i++) {
            sb.append(String.format("%-20s %-10s %-10s %-10s %-10s %-10s %-10s\n",
                    modelo.getValueAt(i, 0),
                    modelo.getValueAt(i, 1),
                    modelo.getValueAt(i, 2),
                    modelo.getValueAt(i, 3),
                    modelo.getValueAt(i, 4),
                    modelo.getValueAt(i, 5),
                    modelo.getValueAt(i, 6)));
        }
        sb.append(String.format("\nCapital Total: %.2f\n", Double.parseDouble(txtCaptal.getText())));
        sb.append(String.format("Lucro Total: %.2f\n", Double.parseDouble(txtLucro.getText())));

        return sb.toString();
    }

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

    // metodo para imprimir o recibo
    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex)throws PrinterException{

        if (pageIndex > 0) {
            
            return NO_SUCH_PAGE;
        }

        String texto = pdfRelatorio();

        g.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        int y = 100;
        for(String linha : texto.split("\n")){
            g.drawString(linha, 10, y);
            y+=15;
        }

        return PAGE_EXISTS;
    }
}

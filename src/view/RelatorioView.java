package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import model.Conexao;
import model.LinhaRelatorio;
import model.RelatorioDAO;


public class RelatorioView extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String[] TITULOS = { "Código", "Data", "Nome", "Detalhe", "Valor" };
    private static final Color VERDE = new Color(0x1E8449);
    private static final Color VERMELHO = new Color(0xC0392B);

    private final JTextField txtInicio = new JTextField(10);
    private final JTextField txtFim = new JTextField(10);
    private final DefaultTableModel modeloEntradas = criarModelo();
    private final DefaultTableModel modeloSaidas = criarModelo();
    private final JLabel lblTotalEntradas = new JLabel("Total de entradas: R$ 0,00");
    private final JLabel lblTotalSaidas = new JLabel("Total de saídas: R$ 0,00");
    private final JLabel lblDiferenca = new JLabel("Diferença (entradas - saídas): R$ 0,00");

    private final RelatorioDAO dao = new RelatorioDAO();

    public RelatorioView() {

        LocalDate hoje = LocalDate.now();
        txtInicio.setText(Conversor.data(hoje.withDayOfMonth(1)));
        txtFim.setText(Conversor.data(hoje));

        JButton btnGerar = new JButton("Gerar relatório");
        btnGerar.addActionListener(e -> gerar());
        txtInicio.addActionListener(e -> gerar()); 
        txtFim.addActionListener(e -> gerar());

        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filtro.setBorder(BorderFactory.createTitledBorder("Período"));
        filtro.add(new JLabel("De (dd/mm/aaaa):"));
        filtro.add(txtInicio);
        filtro.add(new JLabel("até:"));
        filtro.add(txtFim);
        filtro.add(btnGerar);

        JPanel tabelas = new JPanel(new GridLayout(1, 2, 10, 0));
        tabelas.add(painelTabela("Entradas (vendas)", modeloEntradas, lblTotalEntradas));
        tabelas.add(painelTabela("Saídas (compras)", modeloSaidas, lblTotalSaidas));

        lblDiferenca.setFont(lblDiferenca.getFont().deriveFont(Font.BOLD, 18f));
        JPanel resultado = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        resultado.add(lblDiferenca);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(filtro, BorderLayout.NORTH);
        add(tabelas, BorderLayout.CENTER);
        add(resultado, BorderLayout.SOUTH);

        gerar();
    }

    private void gerar() {
        LocalDate inicio;
        LocalDate fim;
        try {
            inicio = Conversor.paraData(txtInicio.getText(), "Data inicial");
            fim = Conversor.paraData(txtFim.getText(), "Data final");
        } catch (IllegalArgumentException e) {
            mostrarErro(e.getMessage());
            return;
        }
        if (inicio == null || fim == null) {
            mostrarErro("Informe a data inicial e a data final.");
            return;
        }
        if (inicio.isAfter(fim)) {
            mostrarErro("A data inicial não pode ser depois da data final.");
            return;
        }

        List<LinhaRelatorio> entradas;
        List<LinhaRelatorio> saidas;
        try {
            entradas = dao.entradas(inicio, fim);
            saidas = dao.saidas(inicio, fim);
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
            return;
        }

        preencher(modeloEntradas, entradas);
        preencher(modeloSaidas, saidas);

        BigDecimal totalEntradas = RelatorioDAO.somar(entradas);
        BigDecimal totalSaidas = RelatorioDAO.somar(saidas);
        BigDecimal diferenca = totalEntradas.subtract(totalSaidas);

        lblTotalEntradas.setText("Total de entradas: " + dinheiro(totalEntradas));
        lblTotalSaidas.setText("Total de saídas: " + dinheiro(totalSaidas));
        lblDiferenca.setText("Diferença (entradas - saídas): " + dinheiro(diferenca));
        lblDiferenca.setForeground(diferenca.signum() >= 0 ? VERDE : VERMELHO);
    }

    private void preencher(DefaultTableModel modelo, List<LinhaRelatorio> linhas) {
        modelo.setRowCount(0);
        for (LinhaRelatorio l : linhas) {
            modelo.addRow(new Object[] { l.getCodigo(), Conversor.data(l.getData()), l.getNome(),
                    l.getDetalhe(), Conversor.numero(l.getValor()) });
        }
    }

    private String dinheiro(BigDecimal valor) {
        return "R$ " + Conversor.numero(valor);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Relatório", JOptionPane.WARNING_MESSAGE);
    }



    private static DefaultTableModel criarModelo() {
        return new DefaultTableModel(TITULOS, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    private static JPanel painelTabela(String titulo, DefaultTableModel modelo, JLabel lblTotal) {
        JTable tabela = new JTable(modelo);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);
        int[] larguras = { 55, 85, 150, 190, 90 };
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }


        DefaultTableCellRenderer direita = new DefaultTableCellRenderer();
        direita.setHorizontalAlignment(SwingConstants.RIGHT);
        tabela.getColumnModel().getColumn(4).setCellRenderer(direita);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD));
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        rodape.add(lblTotal);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createTitledBorder(titulo));
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }
}

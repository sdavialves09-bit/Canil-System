package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import model.Conexao;


public abstract class CadastroPanel<T> extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JComboBox<String> cmbCampo;
    private final JTextField txtBusca = new JTextField(20);
    private final DefaultTableModel modelo;
    private final JTable tabela;
    private final JLabel lblStatus = new JLabel(" ");
    private final String nomePlural;


    private List<T> itens = new ArrayList<>();


    protected CadastroPanel(String nomePlural, String[] camposBusca, String[] titulos, int[] larguras,
            boolean permiteEditarExcluir) {
        this.nomePlural = nomePlural;
        this.cmbCampo = new JComboBox<>(camposBusca);
        this.modelo = new DefaultTableModel(titulos, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        this.tabela = new JTable(modelo);

        JButton btnPesquisar = new JButton("Pesquisar");
        JButton btnLimpar = new JButton("Limpar");
        btnPesquisar.addActionListener(e -> pesquisar());
        txtBusca.addActionListener(e -> pesquisar()); // Enter no campo também pesquisa
        btnLimpar.addActionListener(e -> {
            txtBusca.setText("");
            cmbCampo.setSelectedIndex(0);
            pesquisar();
        });

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        busca.setBorder(BorderFactory.createTitledBorder("Busca"));
        busca.add(new JLabel("Procurar em:"));
        busca.add(cmbCampo);
        busca.add(new JLabel("o texto:"));
        busca.add(txtBusca);
        busca.add(btnPesquisar);
        busca.add(btnLimpar);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }

        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        btnNovo.addActionListener(e -> novo());
        btnEditar.addActionListener(e -> editar());
        btnExcluir.addActionListener(e -> excluir());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        botoes.add(btnNovo);
        if (permiteEditarExcluir) {
            botoes.add(btnEditar);
            botoes.add(btnExcluir);
            tabela.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        editar();
                    }
                }
            });
        }

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(botoes, BorderLayout.WEST);
        rodape.add(lblStatus, BorderLayout.EAST);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(busca, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
    }


    protected abstract List<T> listar(int campo, String texto) throws SQLException;

    protected abstract Object[] linha(T item);


    protected abstract void abrirFormulario(T existente);

    protected abstract void excluirItem(T item) throws SQLException;


    protected abstract String descrever(T item);



    protected final void pesquisar() {
        try {
            itens = listar(cmbCampo.getSelectedIndex(), txtBusca.getText());
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
            return;
        }

        modelo.setRowCount(0);
        for (T item : itens) {
            modelo.addRow(linha(item));
        }
        lblStatus.setText(itens.size() + " " + nomePlural + " encontrado(s)");
    }

    private void novo() {
        abrirFormulario(null); 
        pesquisar();
    }

    private void editar() {
        T selecionado = getSelecionado();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um registro na tabela.");
            return;
        }
        abrirFormulario(selecionado);
        pesquisar();
    }

    private void excluir() {
        T selecionado = getSelecionado();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um registro na tabela.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(this, "Excluir " + descrever(selecionado) + "?",
                "Confirmação", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            excluirItem(selecionado);
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }
        pesquisar();
    }

    protected Window janela() {
        return SwingUtilities.getWindowAncestor(this);
    }

    private T getSelecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : itens.get(linha);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}

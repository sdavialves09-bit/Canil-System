package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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

import model.Cliente;
import model.ClienteDAO;
import model.Conexao;


public class ClientesView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ClienteDAO dao = new ClienteDAO();

    private final JComboBox<String> cmbCampo = new JComboBox<>(ClienteDAO.CAMPOS);
    private final JTextField txtBusca = new JTextField(20);
    private final JButton btnPesquisar = new JButton("Pesquisar");
    private final JButton btnLimpar = new JButton("Limpar");

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] { "Código", "Nome", "CPF", "Telefone", "Cidade", "UF" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private final JLabel lblStatus = new JLabel(" ");


    private List<Cliente> clientes = new ArrayList<>();

    public ClientesView() {
        montarLayout();

        btnPesquisar.addActionListener(e -> pesquisar());
        txtBusca.addActionListener(e -> pesquisar()); 
        btnLimpar.addActionListener(e -> {
            txtBusca.setText("");
            cmbCampo.setSelectedIndex(0);
            pesquisar();
        });

        pesquisar();
    }

    private void montarLayout() {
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
        tabela.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(260);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(110);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(40);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editar();
                }
            }
        });

        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        btnNovo.addActionListener(e -> novo());
        btnEditar.addActionListener(e -> editar());
        btnExcluir.addActionListener(e -> excluir());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        botoes.add(btnNovo);
        botoes.add(btnEditar);
        botoes.add(btnExcluir);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(botoes, BorderLayout.WEST);
        rodape.add(lblStatus, BorderLayout.EAST);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(busca, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
    }



    private void pesquisar() {
        try {
            clientes = dao.listar(cmbCampo.getSelectedIndex(), txtBusca.getText());
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
            return;
        }

        modelo.setRowCount(0);
        for (Cliente c : clientes) {
            modelo.addRow(new Object[] { c.getIdCliente(), c.getNome(), formatarCpf(c.getCpf()),
                    c.getTelefone(), c.getCidade(), c.getUf() });
        }
        lblStatus.setText(clientes.size() + " cliente(s) encontrado(s)");
    }

    private void novo() {
        abrirFormulario(null);
    }

    private void editar() {
        Cliente selecionado = getSelecionado();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela.");
            return;
        }
        abrirFormulario(selecionado);
    }

    private void abrirFormulario(Cliente existente) {

        new ClienteForm(SwingUtilities.getWindowAncestor(this), existente).setVisible(true);
        pesquisar();
    }

    private void excluir() {
        Cliente cliente = getSelecionado();
        if (cliente == null) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela.");
            return;
        }

        try {
            ClienteDAO.Vinculos v = dao.contarVinculos(cliente.getIdCliente());

            String texto;
            if (v.temVinculos()) {
                texto = "O cliente " + cliente.getNome() + " possui:\n\n"
                        + "  • " + v.vendas() + " venda(s)\n"
                        + "  • " + v.entregas() + " entrega(s)\n"
                        + "  • " + v.ocorrencias() + " ocorrência(s)\n\n"
                        + "Excluir o cliente E todos esses registros?\n"
                        + "Os cachorros vendidos voltarão a ficar disponíveis.\n"
                        + "Isso não pode ser desfeito.";
            } else {
                texto = "Excluir o cliente " + cliente.getNome() + "?";
            }

            int resposta = JOptionPane.showConfirmDialog(this, texto, "Confirmação",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (resposta != JOptionPane.YES_OPTION) {
                return;
            }
            if (v.temVinculos()) {
                dao.excluirComTudo(cliente.getIdCliente());
            } else {
                dao.excluir(cliente.getIdCliente());
            }
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }
        pesquisar();
    }

    private Cliente getSelecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : clientes.get(linha);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private String formatarCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }
}

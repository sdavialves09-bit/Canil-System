package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;

import model.Cliente;
import model.ClienteDAO;
import model.Conexao;


public class ClienteForm extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JTextField txtNome = new JTextField(30);
    private final JTextField txtCpf = new JTextField(14);
    private final JTextField txtTelefone = new JTextField(15);
    private final JTextField txtCep = new JTextField(10);
    private final JTextField txtLogradouro = new JTextField(30);
    private final JTextField txtNumero = new JTextField(8);
    private final JTextField txtComplemento = new JTextField(20);
    private final JTextField txtBairro = new JTextField(20);
    private final JTextField txtCidade = new JTextField(20);
    private final JTextField txtUf = new JTextField(3);
    private final JLabel lblErro = new JLabel(" ");
    private final JButton btnSalvar = new JButton("Salvar");
    private final JButton btnCancelar = new JButton("Cancelar");

    private final ClienteDAO dao = new ClienteDAO();
    private final Integer idCliente;

    public ClienteForm(Window dono, Cliente existente) {
        super(dono, existente == null ? "Novo cliente" : "Editar cliente",
                Dialog.ModalityType.APPLICATION_MODAL);

        idCliente = existente == null ? null : existente.getIdCliente();
        if (existente != null) {
            preencherCampos(existente);
        }
        montarLayout();

        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().setDefaultButton(btnSalvar);
        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    private void salvar() {
        Cliente c = new Cliente();
        c.setIdCliente(idCliente);
        c.setNome(txtNome.getText());
        c.setCpf(txtCpf.getText());
        c.setTelefone(txtTelefone.getText());
        c.setCep(txtCep.getText());
        c.setLogradouro(txtLogradouro.getText());
        c.setNumero(txtNumero.getText());
        c.setComplemento(txtComplemento.getText());
        c.setBairro(txtBairro.getText());
        c.setCidade(txtCidade.getText());
        c.setUf(txtUf.getText());

        String erro = c.validar();
        if (erro != null) {
            mostrarErro(erro);
            return;
        }

        try {
            if (idCliente == null) {
                dao.inserir(c);
            } else if (!dao.atualizar(c)) {
                mostrarErro("Registro não encontrado. Ele pode ter sido excluído.");
                return;
            }
            dispose();
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }
    }

    private void mostrarErro(String mensagem) {
        lblErro.setText(mensagem);
        pack();
    }

    private void preencherCampos(Cliente c) {
        txtNome.setText(c.getNome());
        txtCpf.setText(c.getCpf());
        txtTelefone.setText(c.getTelefone());
        txtCep.setText(c.getCep());
        txtLogradouro.setText(c.getLogradouro());
        txtNumero.setText(c.getNumero());
        txtComplemento.setText(c.getComplemento());
        txtBairro.setText(c.getBairro());
        txtCidade.setText(c.getCidade());
        txtUf.setText(c.getUf());
    }

    private void montarLayout() {
        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        int linha = 0;
        adicionarLinha(campos, linha++, "Nome", txtNome);
        adicionarLinha(campos, linha++, "CPF", txtCpf);
        adicionarLinha(campos, linha++, "Telefone", txtTelefone);
        adicionarLinha(campos, linha++, "CEP", txtCep);
        adicionarLinha(campos, linha++, "Logradouro", txtLogradouro);
        adicionarLinha(campos, linha++, "Número", txtNumero);
        adicionarLinha(campos, linha++, "Complemento", txtComplemento);
        adicionarLinha(campos, linha++, "Bairro", txtBairro);
        adicionarLinha(campos, linha++, "Cidade", txtCidade);
        adicionarLinha(campos, linha++, "UF", txtUf);

        lblErro.setForeground(new Color(0xC0392B));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = linha;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(8, 4, 4, 4);
        campos.add(lblErro, gbc);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        botoes.add(btnSalvar);
        botoes.add(btnCancelar);

        setLayout(new BorderLayout());
        add(campos, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
    }

    private void adicionarLinha(JPanel painel, int linha, String rotulo, JTextField campo) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = linha;
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        painel.add(new JLabel(rotulo), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        painel.add(campo, gbc);
    }
}

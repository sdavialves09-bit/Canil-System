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
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import model.Conexao;
import model.Opcao;


public abstract class CadastroForm extends JDialog {

    private static final long serialVersionUID = 1L;

    protected static final String NAO_ENCONTRADO = "Registro não encontrado. Ele pode ter sido excluído.";

    private final JPanel campos = new JPanel(new GridBagLayout());
    private final JLabel lblErro = new JLabel(" ");
    private final JButton btnSalvar = new JButton("Salvar");
    private final JButton btnCancelar = new JButton("Cancelar");
    private int linha = 0;

    protected CadastroForm(Window dono, String titulo) {
        super(dono, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());
    }


    protected abstract String gravar() throws SQLException;


    protected final void adicionar(String rotulo, JComponent campo) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = linha++;
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.NORTHWEST;

        gbc.gridx = 0;
        campos.add(new JLabel(rotulo), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        campos.add(campo, gbc);
    }

    /** Chamar no fim do construtor, depois de adicionar todos os campos. */
    protected final void montar() {
        lblErro.setForeground(new Color(0xC0392B));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = linha;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(8, 4, 4, 4);
        campos.add(lblErro, gbc);
        campos.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        botoes.add(btnSalvar);
        botoes.add(btnCancelar);

        setLayout(new BorderLayout());
        add(campos, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnSalvar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private void salvar() {
        try {
            String erro = gravar();
            if (erro != null) {
                mostrarErro(erro);
            } else {
                dispose();
            }
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }
    }

    protected final void mostrarErro(String mensagem) {
        lblErro.setText(mensagem);
        pack();
    }

    // ---------- listas de seleção (cliente, venda, fornecedor...) ----------

    /** Coloca as opções na lista de seleção. */
    protected static void carregar(JComboBox<Opcao> combo, List<Opcao> opcoes) {
        for (Opcao o : opcoes) {
            combo.addItem(o);
        }
    }

    /** Seleciona na lista a opção com esse id (ou a primeira, se id for null). */
    protected static void selecionar(JComboBox<Opcao> combo, Integer id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (Objects.equals(combo.getItemAt(i).getId(), id)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    /** Id da opção escolhida (null se for "(nenhum)"). */
    protected static Integer idSelecionado(JComboBox<Opcao> combo) {
        Opcao o = (Opcao) combo.getSelectedItem();
        return o == null ? null : o.getId();
    }
}

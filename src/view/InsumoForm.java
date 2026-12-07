package view;

import java.awt.Window;
import java.math.BigDecimal;
import java.sql.SQLException;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import model.Insumo;
import model.InsumoDAO;


public class InsumoForm extends CadastroForm {

    private static final long serialVersionUID = 1L;

    private final JTextField txtNome = new JTextField(28);
    private final JComboBox<String> cmbTipo = new JComboBox<>(
            new String[] { Insumo.RACAO, Insumo.MEDICAMENTO, Insumo.LIMPEZA });
    private final JTextField txtUnidade = new JTextField(8);
    private final JTextField txtQtdAtual = new JTextField(12);
    private final JTextField txtQtdMinima = new JTextField(12);

    private final InsumoDAO dao = new InsumoDAO();
    private final Integer id;


    public InsumoForm(Window dono, Insumo existente) {
        super(dono, existente == null ? "Novo insumo" : "Editar insumo");
        id = existente == null ? null : existente.getIdInsumo();

        adicionar("Nome", txtNome);
        adicionar("Tipo", cmbTipo);
        adicionar("Unidade de medida", txtUnidade);
        adicionar("Quantidade atual", txtQtdAtual);
        adicionar("Quantidade mínima", txtQtdMinima);

        if (existente == null) {
            txtQtdAtual.setText(Conversor.paraCampo(BigDecimal.ZERO));
        } else {
            txtNome.setText(existente.getNome());
            cmbTipo.setSelectedItem(existente.getTipo());
            txtUnidade.setText(existente.getUnidadeMedida());
            txtQtdAtual.setText(Conversor.paraCampo(existente.getQuantidadeAtual()));
            txtQtdAtual.setEnabled(false); // depois de criado, só muda por movimentações de estoque
            txtQtdMinima.setText(Conversor.paraCampo(existente.getQuantidadeMinima()));
        }
        montar();
    }

    @Override
    protected String gravar() throws SQLException {
        Insumo i = new Insumo();
        i.setIdInsumo(id);
        i.setNome(txtNome.getText());
        i.setTipo((String) cmbTipo.getSelectedItem());
        i.setUnidadeMedida(txtUnidade.getText());
        try {
            i.setQuantidadeAtual(Conversor.paraDecimal(txtQtdAtual.getText(), "Quantidade atual"));
            i.setQuantidadeMinima(Conversor.paraDecimal(txtQtdMinima.getText(), "Quantidade mínima"));
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }

        String erro = i.validar();
        if (erro != null) {
            return erro;
        }
        if (id == null) {
            dao.inserir(i);
        } else if (!dao.atualizar(i)) {
            return NAO_ENCONTRADO;
        }
        return null;
    }
}

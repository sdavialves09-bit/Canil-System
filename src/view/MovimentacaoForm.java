package view;

import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import model.Conexao;
import model.MovimentacaoEstoque;
import model.MovimentacaoEstoqueDAO;
import model.Opcao;


public class MovimentacaoForm extends CadastroForm {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Opcao> cmbInsumo = new JComboBox<>();
    private final JComboBox<Opcao> cmbCompra = new JComboBox<>();
    private final JComboBox<String> cmbTipo = new JComboBox<>(
            new String[] { MovimentacaoEstoque.ENTRADA, MovimentacaoEstoque.SAIDA });
    private final JTextField txtQuantidade = new JTextField(12);
    private final JTextField txtData = new JTextField(14);

    private final MovimentacaoEstoqueDAO dao = new MovimentacaoEstoqueDAO();

    public MovimentacaoForm(Window dono) {
        super(dono, "Nova movimentação de estoque");

        try {
            carregar(cmbInsumo, Opcao.comNenhum(Opcao.insumos()));
            carregar(cmbCompra, Opcao.comNenhum(Opcao.compras()));
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }

        txtData.setToolTipText("Formato dd/mm/aaaa hh:mm");
        txtData.setText(Conversor.dataHora(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)));

        adicionar("Insumo", cmbInsumo);
        adicionar("Compra (opcional)", cmbCompra);
        adicionar("Tipo", cmbTipo);
        adicionar("Quantidade", txtQuantidade);
        adicionar("Data e hora (dd/mm/aaaa hh:mm)", txtData);
        montar();
    }

    @Override
    protected String gravar() throws SQLException {
        MovimentacaoEstoque m = new MovimentacaoEstoque();
        m.setIdInsumo(idSelecionado(cmbInsumo));
        m.setIdCompra(idSelecionado(cmbCompra));
        m.setTipo((String) cmbTipo.getSelectedItem());
        try {
            m.setQuantidade(Conversor.paraDecimal(txtQuantidade.getText(), "Quantidade"));
            m.setDataMovimentacao(Conversor.paraDataHora(txtData.getText(), "Data e hora"));
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }

        String erro = m.validar();
        if (erro != null) {
            return erro;
        }
        // grava a movimentação e atualiza o estoque do insumo (erro, se houver, volta como texto)
        return dao.registrar(m);
    }
}

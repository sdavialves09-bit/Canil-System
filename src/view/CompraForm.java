package view;

import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import model.Compra;
import model.CompraDAO;
import model.Conexao;
import model.Opcao;


public class CompraForm extends CadastroForm {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Opcao> cmbFornecedor = new JComboBox<>();
    private final JComboBox<String> cmbCategoria = new JComboBox<>(new String[] {
            Compra.VETERINARIO, Compra.RACAO_ESTOQUE, Compra.COMPRA_CACHORRO, Compra.COMBUSTIVEL });
    private final JTextField txtDescricao = new JTextField(30);
    private final JTextField txtValor = new JTextField(12);
    private final JTextField txtData = new JTextField(10);

    private final CompraDAO dao = new CompraDAO();
    private final Integer id;

    public CompraForm(Window dono, Compra existente) {
        super(dono, existente == null ? "Nova compra" : "Editar compra");
        id = existente == null ? null : existente.getIdCompra();

        try {
            carregar(cmbFornecedor, Opcao.comNenhum(Opcao.fornecedores()));
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }

        adicionar("Fornecedor", cmbFornecedor);
        adicionar("Categoria", cmbCategoria);
        adicionar("Descrição", txtDescricao);
        adicionar("Valor", txtValor);
        adicionar("Data da compra (dd/mm/aaaa)", txtData);

        if (existente == null) {
            txtData.setText(Conversor.data(LocalDate.now()));
        } else {
            selecionar(cmbFornecedor, existente.getIdFornecedor());
            cmbCategoria.setSelectedItem(existente.getCategoria());
            txtDescricao.setText(existente.getDescricao());
            txtValor.setText(Conversor.paraCampo(existente.getValor()));
            txtData.setText(Conversor.data(existente.getDataCompra()));
        }
        montar();
    }

    @Override
    protected String gravar() throws SQLException {
        Compra c = new Compra();
        c.setIdCompra(id);
        c.setIdFornecedor(idSelecionado(cmbFornecedor));
        c.setCategoria((String) cmbCategoria.getSelectedItem());
        c.setDescricao(txtDescricao.getText());
        try {
            c.setValor(Conversor.paraDecimal(txtValor.getText(), "Valor"));
            c.setDataCompra(Conversor.paraData(txtData.getText(), "Data da compra"));
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }

        String erro = c.validar();
        if (erro != null) {
            return erro;
        }
        if (id == null) {
            dao.inserir(c);
        } else if (!dao.atualizar(c)) {
            return NAO_ENCONTRADO;
        }
        return null;
    }
}

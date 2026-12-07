package view;

import java.awt.Window;
import java.sql.SQLException;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import model.Conexao;
import model.ItemVenda;
import model.ItemVendaDAO;
import model.Opcao;


public class ItemVendaForm extends CadastroForm {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Opcao> cmbVenda = new JComboBox<>();
    private final JComboBox<String> cmbTipo = new JComboBox<>(
            new String[] { ItemVenda.TIPO_CACHORRO, ItemVenda.TIPO_ENTREGA });
    private final JComboBox<Opcao> cmbCachorro = new JComboBox<>();
    private final JComboBox<Opcao> cmbEntrega = new JComboBox<>();
    private final JTextField txtValor = new JTextField(12);

    private final ItemVendaDAO dao = new ItemVendaDAO();
    private final Integer id;


    public ItemVendaForm(Window dono, ItemVenda existente) {
        super(dono, existente == null ? "Novo item de venda" : "Editar item de venda");
        id = existente == null ? null : existente.getIdItemVenda();

        try {
            carregar(cmbVenda, Opcao.comNenhum(Opcao.vendas()));
            carregar(cmbCachorro, Opcao.comNenhum(Opcao.cachorros()));
            carregar(cmbEntrega, Opcao.comNenhum(Opcao.entregas()));
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }

        adicionar("Venda", cmbVenda);
        adicionar("Tipo do item", cmbTipo);
        adicionar("Cachorro (se tipo cachorro)", cmbCachorro);
        adicionar("Entrega (se tipo entrega)", cmbEntrega);
        adicionar("Valor unitário", txtValor);

        if (existente != null) {
            selecionar(cmbVenda, existente.getIdVenda());
            cmbTipo.setSelectedItem(existente.getTipoItem());
            selecionar(cmbCachorro, existente.getIdCachorro());
            selecionar(cmbEntrega, existente.getIdEntrega());
            txtValor.setText(Conversor.paraCampo(existente.getValorUnitario()));
        }
        montar();
    }

    @Override
    protected String gravar() throws SQLException {
        ItemVenda i = new ItemVenda();
        i.setIdItemVenda(id);
        i.setIdVenda(idSelecionado(cmbVenda));
        i.setTipoItem((String) cmbTipo.getSelectedItem());
        i.setIdCachorro(idSelecionado(cmbCachorro));
        i.setIdEntrega(idSelecionado(cmbEntrega));
        try {
            i.setValorUnitario(Conversor.paraDecimal(txtValor.getText(), "Valor unitário"));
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

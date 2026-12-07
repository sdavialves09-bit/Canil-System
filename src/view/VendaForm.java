package view;

import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import model.Conexao;
import model.Opcao;
import model.Venda;
import model.VendaDAO;


public class VendaForm extends CadastroForm {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Opcao> cmbCliente = new JComboBox<>();
    private final JTextField txtData = new JTextField(10);
    private final JTextField txtValor = new JTextField(12);
    private final JTextField txtPagamento = new JTextField(20);

    private final VendaDAO dao = new VendaDAO();
    private final Integer id;


    public VendaForm(Window dono, Venda existente) {
        super(dono, existente == null ? "Nova venda" : "Editar venda");
        id = existente == null ? null : existente.getIdVenda();

        try {
            carregar(cmbCliente, Opcao.comNenhum(Opcao.clientes()));
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }

        adicionar("Cliente", cmbCliente);
        adicionar("Data da venda (dd/mm/aaaa)", txtData);
        adicionar("Valor total", txtValor);
        adicionar("Forma de pagamento", txtPagamento);

        if (existente == null) {
            txtData.setText(Conversor.data(LocalDate.now()));
        } else {
            selecionar(cmbCliente, existente.getIdCliente());
            txtData.setText(Conversor.data(existente.getDataVenda()));
            txtValor.setText(Conversor.paraCampo(existente.getValorTotal()));
            txtPagamento.setText(existente.getFormaPagamento());
        }
        montar();
    }

    @Override
    protected String gravar() throws SQLException {
        Venda v = new Venda();
        v.setIdVenda(id);
        v.setIdCliente(idSelecionado(cmbCliente));
        v.setFormaPagamento(txtPagamento.getText());
        try {
            v.setDataVenda(Conversor.paraData(txtData.getText(), "Data da venda"));
            v.setValorTotal(Conversor.paraDecimal(txtValor.getText(), "Valor total"));
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }

        String erro = v.validar();
        if (erro != null) {
            return erro;
        }
        if (id == null) {
            dao.inserir(v);
        } else if (!dao.atualizar(v)) {
            return NAO_ENCONTRADO;
        }
        return null;
    }
}

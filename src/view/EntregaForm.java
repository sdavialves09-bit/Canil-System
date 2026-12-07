package view;

import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import model.Conexao;
import model.Entrega;
import model.EntregaDAO;
import model.Opcao;


public class EntregaForm extends CadastroForm {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Opcao> cmbVenda = new JComboBox<>();
    private final JTextField txtEndereco = new JTextField(35);
    private final JTextField txtData = new JTextField(10);
    private final JTextField txtCusto = new JTextField(12);
    private final JComboBox<String> cmbStatus = new JComboBox<>(
            new String[] { Entrega.PENDENTE, Entrega.EM_ROTA, Entrega.ENTREGUE });

    private final EntregaDAO dao = new EntregaDAO();
    private final Integer id;


    public EntregaForm(Window dono, Entrega existente) {
        super(dono, existente == null ? "Nova entrega" : "Editar entrega");
        id = existente == null ? null : existente.getIdEntrega();

        try {
            carregar(cmbVenda, Opcao.comNenhum(Opcao.vendas()));
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }

        adicionar("Venda", cmbVenda);
        adicionar("Endereço de entrega", txtEndereco);
        adicionar("Data da entrega (dd/mm/aaaa)", txtData);
        adicionar("Custo de transporte", txtCusto);
        adicionar("Status", cmbStatus);

        if (existente == null) {
            txtData.setText(Conversor.data(LocalDate.now()));
            txtCusto.setText("0,00");
        } else {
            selecionar(cmbVenda, existente.getIdVenda());
            txtEndereco.setText(existente.getEnderecoEntrega());
            txtData.setText(Conversor.data(existente.getDataEntrega()));
            txtCusto.setText(Conversor.paraCampo(existente.getCustoTransporte()));
            cmbStatus.setSelectedItem(existente.getStatus());
        }
        montar();
    }

    @Override
    protected String gravar() throws SQLException {
        Entrega e = new Entrega();
        e.setIdEntrega(id);
        e.setIdVenda(idSelecionado(cmbVenda));
        e.setEnderecoEntrega(txtEndereco.getText());
        e.setStatus((String) cmbStatus.getSelectedItem());
        try {
            e.setDataEntrega(Conversor.paraData(txtData.getText(), "Data da entrega"));
            e.setCustoTransporte(Conversor.paraDecimal(txtCusto.getText(), "Custo de transporte"));
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }

        String erro = e.validar();
        if (erro != null) {
            return erro;
        }
        if (id == null) {
            dao.inserir(e);
        } else if (!dao.atualizar(e)) {
            return NAO_ENCONTRADO;
        }
        return null;
    }
}

package view;

import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import model.Conexao;
import model.Ocorrencia;
import model.OcorrenciaDAO;
import model.Opcao;


public class OcorrenciaForm extends CadastroForm {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Opcao> cmbVenda = new JComboBox<>();
    private final JComboBox<Opcao> cmbCompra = new JComboBox<>();
    private final JComboBox<Opcao> cmbEntrega = new JComboBox<>();
    private final JTextArea txtDescricao = new JTextArea(4, 30);
    private final JTextField txtData = new JTextField(14);

    private final OcorrenciaDAO dao = new OcorrenciaDAO();
    private final Integer id;


    public OcorrenciaForm(Window dono, Ocorrencia existente) {
        super(dono, existente == null ? "Nova ocorrência" : "Editar ocorrência");
        id = existente == null ? null : existente.getIdOcorrencia();

        try {
            carregar(cmbVenda, Opcao.comNenhum(Opcao.vendas()));
            carregar(cmbCompra, Opcao.comNenhum(Opcao.compras()));
            carregar(cmbEntrega, Opcao.comNenhum(Opcao.entregas()));
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }

        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);
        txtData.setToolTipText("Formato dd/mm/aaaa hh:mm");

        adicionar("Venda", cmbVenda);
        adicionar("Compra", cmbCompra);
        adicionar("Entrega", cmbEntrega);
        adicionar("Descrição", new JScrollPane(txtDescricao));
        adicionar("Data e hora (dd/mm/aaaa hh:mm)", txtData);

        if (existente == null) {
            txtData.setText(Conversor.dataHora(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)));
        } else {
            selecionar(cmbVenda, existente.getIdVenda());
            selecionar(cmbCompra, existente.getIdCompra());
            selecionar(cmbEntrega, existente.getIdEntrega());
            txtDescricao.setText(existente.getDescricao());
            txtData.setText(Conversor.dataHora(existente.getDataOcorrencia()));
        }
        montar();
    }

    @Override
    protected String gravar() throws SQLException {
        Ocorrencia o = new Ocorrencia();
        o.setIdOcorrencia(id);
        o.setIdVenda(idSelecionado(cmbVenda));
        o.setIdCompra(idSelecionado(cmbCompra));
        o.setIdEntrega(idSelecionado(cmbEntrega));
        o.setDescricao(txtDescricao.getText());
        try {
            o.setDataOcorrencia(Conversor.paraDataHora(txtData.getText(), "Data e hora"));
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }

        String erro = o.validar();
        if (erro != null) {
            return erro;
        }
        if (id == null) {
            dao.inserir(o);
        } else if (!dao.atualizar(o)) {
            return NAO_ENCONTRADO;
        }
        return null;
    }
}

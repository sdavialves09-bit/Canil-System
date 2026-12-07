package view;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

import model.Conexao;


public class PrincipalView extends JFrame {

    private static final long serialVersionUID = 1L;

    public PrincipalView(String login) {
        super("Canil - " + login);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Clientes", new ClientesView());
        abas.addTab("Cachorros", new CachorrosView());
        abas.addTab("Vendas", new VendasView());
        abas.addTab("Itens de venda", new ItensVendaView());
        abas.addTab("Entregas", new EntregasView());
        abas.addTab("Ocorrências", new OcorrenciasView());
        abas.addTab("Fornecedores", new FornecedoresView());
        abas.addTab("Compras", new ComprasView());
        abas.addTab("Insumos", new InsumosView());
        abas.addTab("Estoque", new EstoqueView());
        abas.addTab("Relatório", new RelatorioView());
        add(abas);

        // Fecha a conexão com o banco quando o programa encerra
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                Conexao.fechar();
            }
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
    }
}

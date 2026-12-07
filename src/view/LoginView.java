package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import model.Conexao;
import model.UsuarioDAO;

public class LoginView extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTextField txtLogin = new JTextField(18);
    private final JPasswordField txtSenha = new JPasswordField(18);
    private final JButton btnEntrar = new JButton("Entrar");
    private final JLabel lblErro = new JLabel(" ", SwingConstants.CENTER);

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public LoginView() {
        super("Login - Canil");
        montarLayout();

        btnEntrar.addActionListener(e -> entrar());

        // Fecha a conexão com o banco quando o programa encerra
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                Conexao.fechar();
            }
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getRootPane().setDefaultButton(btnEntrar); // Enter aciona o botão
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void entrar() {
        String login = txtLogin.getText().trim();
        String senha = new String(txtSenha.getPassword());

        if (login.isEmpty() || senha.isEmpty()) {
            mostrarErro("Informe login e senha.");
            return;
        }

        try {
            if (usuarioDAO.autenticar(login, senha)) {
                new PrincipalView(login).setVisible(true);
                dispose(); // fecha a tela de login
            } else {
                mostrarErro("Login ou senha inválidos.");
                txtSenha.setText("");
            }
        } catch (SQLException e) {
            mostrarErro(Conexao.mensagem(e));
        }
    }

    private void mostrarErro(String mensagem) {
        lblErro.setText(mensagem);
        pack();
    }

    private void montarLayout() {
        JLabel lblTitulo = new JLabel("Sistema do Canil", SwingConstants.CENTER);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 20f));
        lblErro.setForeground(new Color(0xC0392B));

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(new EmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 16, 0);
        painel.add(lblTitulo, gbc);

        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridy = 1;
        painel.add(new JLabel("Login"), gbc);
        gbc.gridy = 2;
        painel.add(txtLogin, gbc);
        gbc.gridy = 3;
        painel.add(new JLabel("Senha"), gbc);
        gbc.gridy = 4;
        painel.add(txtSenha, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(14, 0, 6, 0);
        painel.add(btnEntrar, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(6, 0, 0, 0);
        painel.add(lblErro, gbc);

        setContentPane(painel);
    }
}

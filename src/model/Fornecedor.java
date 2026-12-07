package model;

public class Fornecedor {

    private Integer idFornecedor;
    private String nome;
    private String telefone;
    private String email;
    private String tipoFornecido;

  
    public String validar() {
        nome = Validacao.aparar(nome);
        telefone = Validacao.aparar(telefone);
        email = Validacao.aparar(email);
        tipoFornecido = Validacao.aparar(tipoFornecido);

        String erro = Validacao.primeiro(
                Validacao.obrigatorio(nome, "O nome", 100),
                Validacao.opcional(telefone, "O telefone", 15),
                Validacao.opcional(email, "O e-mail", 100),
                Validacao.obrigatorio(tipoFornecido, "O tipo fornecido", 100));
        if (erro == null && !email.isEmpty() && !email.contains("@")) {
            erro = "E-mail inválido.";
        }
        if (erro == null && telefone.isEmpty() && email.isEmpty()) {
            erro = "Informe ao menos um telefone ou um e-mail.";
        }

        if (telefone.isEmpty()) {
            telefone = null;
        }
        if (email.isEmpty()) {
            email = null;
        }
        return erro;
    }

    public Integer getIdFornecedor() { return idFornecedor; }
    public void setIdFornecedor(Integer idFornecedor) { this.idFornecedor = idFornecedor; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTipoFornecido() { return tipoFornecido; }
    public void setTipoFornecido(String tipoFornecido) { this.tipoFornecido = tipoFornecido; }
}

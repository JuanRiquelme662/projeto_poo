package br.edu.cs.poo.ac.seguro.entidades;
import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;

@Getter
@Setter
@AllArgsConstructor
public class Veiculo implements Registro {
    private String placa;
    private int ano;
    private Segurado proprietario;
    private CategoriaVeiculo categoria;

    /**
     * Compatibilidade com os testes antigos (5 argumentos).
     * O proprietario unico e escolhido entre os dois informados.
     */
    @Deprecated
    public Veiculo(String placa, int ano, SeguradoEmpresa proprietarioEmpresa,
            SeguradoPessoa proprietarioPessoa, CategoriaVeiculo categoria) {
        this(placa, ano,
                proprietarioEmpresa != null ? proprietarioEmpresa : proprietarioPessoa,
                categoria);
    }

    @Override
    public String getIdUnico() {
        return placa;
    }
}

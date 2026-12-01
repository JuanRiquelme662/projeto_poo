package br.edu.cs.poo.ac.seguro.mediators;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.cs.poo.ac.seguro.daos.ApoliceDAO;
import br.edu.cs.poo.ac.seguro.daos.SinistroDAO;
import br.edu.cs.poo.ac.seguro.daos.VeiculoDAO;
import br.edu.cs.poo.ac.seguro.entidades.Apolice;
import br.edu.cs.poo.ac.seguro.entidades.Registro;
import br.edu.cs.poo.ac.seguro.entidades.Sinistro;
import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.excecoes.ExcecaoValidacaoDados;

public class SinistroMediator {

	private static final SinistroMediator instancia = new SinistroMediator();

	private VeiculoDAO daoVeiculo = new VeiculoDAO();
	private ApoliceDAO daoApolice = new ApoliceDAO();
	private SinistroDAO daoSinistro = new SinistroDAO();

	private SinistroMediator() {
	}

	public static SinistroMediator getInstancia() {
		return instancia;
	}

	public String incluirSinistro(DadosSinistro dados, LocalDateTime dataHoraAtual) throws ExcecaoValidacaoDados {
		ExcecaoValidacaoDados exc = new ExcecaoValidacaoDados();
		List<String> msgs = exc.getMensagens();
		if (dados == null) {
			msgs.add("Dados do sinistro devem ser informados");
			throw exc;
		}

		LocalDateTime dh = dados.getDataHoraSinistro();
		if (dh == null) {
			msgs.add("Data/hora do sinistro deve ser informada");
		} else if (!dh.isBefore(dataHoraAtual)) {
			msgs.add("Data/hora do sinistro deve ser menor que a data/hora atual");
		}

		String placa = dados.getPlaca();
		boolean placaInformada = !StringUtils.ehNuloOuBranco(placa);
		if (!placaInformada) {
			msgs.add("Placa do Veículo deve ser informada");
		}

		String usuario = dados.getUsuarioRegistro();
		if (StringUtils.ehNuloOuBranco(usuario)) {
			msgs.add("Usuário do registro de sinistro deve ser informado");
		}

		if (dados.getValorSinistro() <= 0) {
			msgs.add("Valor do sinistro deve ser maior que zero");
		}

		TipoSinistro tipo = TipoSinistro.getTipoSinistro(dados.getCodigoTipoSinistro());
		if (tipo == null) {
			msgs.add("Código do tipo de sinistro inválido");
		}

		Veiculo veiculo = null;
		if (placaInformada) {
			veiculo = daoVeiculo.buscar(placa);
			if (veiculo == null) {
				msgs.add("Veículo não cadastrado");
			}
		}

		if (!msgs.isEmpty()) {
			throw exc;
		}

		Apolice apolice = buscarApoliceVigente(placa, dh);
		if (apolice == null) {
			msgs.add("Não existe apólice vigente para o veículo");
			throw exc;
		}

		BigDecimal valor = new BigDecimal(dados.getValorSinistro());
		if (valor.compareTo(apolice.getValorMaximoSegurado()) > 0) {
			msgs.add("Valor do sinistro não pode ultrapassar o valor máximo segurado constante na apólice");
			throw exc;
		}

		String numeroApolice = apolice.getNumero();
		int sequencial = proximoSequencial(numeroApolice);
		String numero = "S" + numeroApolice + String.format("%03d", sequencial);

		Sinistro sinistro = new Sinistro(numero, veiculo, dh, dataHoraAtual, usuario, valor, tipo);
		sinistro.setNumeroApolice(numeroApolice);
		sinistro.setSequencial(sequencial);

		if (!daoSinistro.incluir(sinistro)) {
			msgs.add("Sinistro não pôde ser incluído");
			throw exc;
		}
		return numero;
	}

	private Apolice buscarApoliceVigente(String placa, LocalDateTime dh) {
		LocalDate data = dh.toLocalDate();
		for (Registro r : daoApolice.buscarTodos()) {
			Apolice ap = (Apolice) r;
			Veiculo v = ap.getVeiculo();
			LocalDate inicio = ap.getDataInicioVigencia();
			if (v != null && placa.equals(v.getPlaca()) && inicio != null
					&& !data.isBefore(inicio) && data.isBefore(inicio.plusYears(1))) {
				return ap;
			}
		}
		return null;
	}

	private int proximoSequencial(String numeroApolice) {
		List<Sinistro> mesmaApolice = new ArrayList<Sinistro>();
		for (Registro r : daoSinistro.buscarTodos()) {
			Sinistro s = (Sinistro) r;
			if (numeroApolice.equals(s.getNumeroApolice())) {
				mesmaApolice.add(s);
			}
		}
		if (mesmaApolice.isEmpty()) {
			return 1;
		}
		Collections.sort(mesmaApolice, new ComparadorSinistroSequencial());
		return mesmaApolice.get(mesmaApolice.size() - 1).getSequencial() + 1;
	}
}

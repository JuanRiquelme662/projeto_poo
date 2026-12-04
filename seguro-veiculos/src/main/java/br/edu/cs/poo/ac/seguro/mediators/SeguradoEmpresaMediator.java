package br.edu.cs.poo.ac.seguro.mediators;

import br.edu.cs.poo.ac.seguro.daos.SeguradoEmpresaDAO;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoEmpresa;

public class SeguradoEmpresaMediator {

	private static final SeguradoEmpresaMediator instancia = new SeguradoEmpresaMediator();

	// Atributos inicializados na pr\u00f3pria declara\u00e7\u00e3o
	private SeguradoMediator seguradoMediator = SeguradoMediator.getInstancia();
	private SeguradoEmpresaDAO dao = new SeguradoEmpresaDAO();

	private SeguradoEmpresaMediator() {
	}

	public static SeguradoEmpresaMediator getInstancia() {
		return instancia;
	}

	public String validarCnpj(String cnpj) {
		if (StringUtils.ehNuloOuBranco(cnpj)) {
			return "CNPJ deve ser informado";
		}
		if (cnpj.length() != 14) {
			return "CNPJ deve ter 14 caracteres";
		}
		if (!ValidadorCpfCnpj.ehCnpjValido(cnpj)) {
			return "CNPJ com d\u00edgito inv\u00e1lido";
		}
		return null;
	}

	// tem que ser > 0
	public String validarFaturamento(double faturamento) {
		if (faturamento <= 0) {
			return "Faturamento deve ser maior que zero";
		}
		return null;
	}

	public String validarSeguradoEmpresa(SeguradoEmpresa seg) {
		if (seg == null) {
			return "Segurado empresa deve ser informado";
		}

		String msg = seguradoMediator.validarNome(seg.getNome());
		if (msg != null) {
			return msg;
		}
		msg = seguradoMediator.validarEndereco(seg.getEndereco());
		if (msg != null) {
			return msg;
		}

		if (seg.getDataAbertura() == null) {
			return "Data da abertura deve ser informada";
		}
		msg = seguradoMediator.validarDataCriacao(seg.getDataAbertura());
		if (msg != null) {
			return msg;
		}

		msg = validarCnpj(seg.getCnpj());
		if (msg != null) {
			return msg;
		}
		return validarFaturamento(seg.getFaturamento());
	}

	public String incluirSeguradoEmpresa(SeguradoEmpresa seg) {
		String msg = validarSeguradoEmpresa(seg);
		if (msg != null) {
			return msg;
		}
		// false = o CNPJ j\u00e1 est\u00e1 cadastrado
		if (!dao.incluir(seg)) {
			return "CNPJ do segurado empresa j\u00e1 existente";
		}
		return null;
	}

	public String alterarSeguradoEmpresa(SeguradoEmpresa seg) {
		String msg = validarSeguradoEmpresa(seg);
		if (msg != null) {
			return msg;
		}
		// false = o CNPJ N\u00c3O est\u00e1 cadastrado
		if (!dao.alterar(seg)) {
			return "CNPJ do segurado empresa n\u00e3o existente";
		}
		return null;
	}

	public String excluirSeguradoEmpresa(String cnpj) {

		// basta o DAO dizer se existe ou n\u00e3o.
		if (!dao.excluir(cnpj)) {
			return "CNPJ do segurado empresa n\u00e3o existente";
		}
		return null;
	}

	public SeguradoEmpresa buscarSeguradoEmpresa(String cnpj) {
		return dao.buscar(cnpj);
	}
}

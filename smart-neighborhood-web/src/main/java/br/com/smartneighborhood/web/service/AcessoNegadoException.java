package br.com.smartneighborhood.web.service;

/**
 * O usuário está logado, mas não pode fazer esta operação sobre este registro
 * (ex.: morador abrindo a ocorrência de outro morador). Vira HTTP 403.
 * As permissões por perfil ficam no SecurityConfig; esta exceção cobre as regras "por registro".
 */
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}

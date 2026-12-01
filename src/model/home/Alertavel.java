package model.home;

/**
 * Contrato que define qualquer elemento da propriedade capaz de emitir
 * alertas técnicos, sanitários ou de manejo prioritário para o produtor.
 */
public interface Alertavel {

    /** Verifica se existe alguma pendência ou aviso ativo no momento. */
    boolean temAlertaAtivo();

    /** Retorna a mensagem descritiva do alerta para exibição no painel ou cartilha. */
    String getMensagemAlerta();
}


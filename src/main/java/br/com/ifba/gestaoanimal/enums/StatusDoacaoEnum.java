package br.com.ifba.gestaoanimal.enums;

// Situação da doação.
// AGUARDANDO: a pessoa avisou pelo site que vai doar; a equipe ainda não recebeu.
// RECEBIDA: a equipe recebeu (as doações cadastradas pela equipe já nascem assim).
// CANCELADA: a doação avisada não chegou.
public enum StatusDoacaoEnum {
    AGUARDANDO, RECEBIDA, CANCELADA;
}

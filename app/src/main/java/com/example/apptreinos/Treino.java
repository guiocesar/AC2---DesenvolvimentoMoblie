package com.example.apptreinos;

import java.io.Serializable;

public class Treino implements Serializable {
    private String id;
    private String nome;
    private String tipoAtividade;
    private String data;
    private int duracao;
    private String intensidade;
    private boolean concluido;
    private long timestamp;

    public Treino() {}

    public Treino(String nome, String tipoAtividade, String data, int duracao, 
                  String intensidade, boolean concluido) {
        this.nome = nome;
        this.tipoAtividade = tipoAtividade;
        this.data = data;
        this.duracao = duracao;
        this.intensidade = intensidade;
        this.concluido = concluido;
        this.timestamp = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTipoAtividade() { return tipoAtividade; }
    public void setTipoAtividade(String tipoAtividade) { this.tipoAtividade = tipoAtividade; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    public int getDuracao() { return duracao; }
    public void setDuracao(int duracao) { this.duracao = duracao; }

    public String getIntensidade() { return intensidade; }
    public void setIntensidade(String intensidade) { this.intensidade = intensidade; }

    public boolean isConcluido() { return concluido; }
    public void setConcluido(boolean concluido) { this.concluido = concluido; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "Treino{" +
                "id='" + id + '\'' +
                ", nome='" + nome + '\'' +
                ", tipoAtividade='" + tipoAtividade + '\'' +
                ", data='" + data + '\'' +
                ", duracao=" + duracao +
                ", intensidade='" + intensidade + '\'' +
                ", concluido=" + concluido +
                '}';
    }
}

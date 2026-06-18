package view;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Pokemon {
    private SimpleIntegerProperty id;
    private SimpleIntegerProperty numero;
    private SimpleStringProperty nome;
    private SimpleStringProperty tipo1;
    private SimpleStringProperty tipo2;

    public Pokemon(int id, int numero, String nome, String tipo1, String tipo2) {
        this.id = new SimpleIntegerProperty(id);
        this.numero = new SimpleIntegerProperty(numero);
        this.nome = new SimpleStringProperty(nome);
        this.tipo1 = new SimpleStringProperty(tipo1);
        this.tipo2 = new SimpleStringProperty(tipo2);
    }

    public int getId() { return id.get(); }
    public int getNumero() { return numero.get(); }
    public String getNome() { return nome.get(); }
    public String getTipo1() { return tipo1.get(); }
    public String getTipo2() { return tipo2.get(); }
}
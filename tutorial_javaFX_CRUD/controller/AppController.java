package controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import model.PokemonRepositorio;
import view.AppView;

public class AppController implements Initializable {

    @FXML private TableView<view.Pokemon> tabela;
    @FXML private TableColumn<view.Pokemon, Integer> idCol;
    @FXML private TableColumn<view.Pokemon, Integer> numeroCol;
    @FXML private TableColumn<view.Pokemon, String> nomeCol;
    @FXML private TableColumn<view.Pokemon, String> tipo1Col;
    @FXML private TableColumn<view.Pokemon, String> tipo2Col;

    @FXML private TextField idField;
    @FXML private TextField numeroField;
    @FXML private TextField nomeField;
    @FXML private TextField tipo1Field;
    @FXML private TextField tipo2Field;

    @FXML private Button adicionarButton;
    @FXML private Button salvarButton;
    @FXML private Button cancelarButton;

    AppView appView;

    private static model.Database database = new model.Database("pokedex.sqlite");
    private static model.PokemonRepositorio pokemonRepo =
        new model.PokemonRepositorio(database);

    public AppController() {
        this.appView = new AppView();
    }

    public static void main(String[] args) throws Exception {
        AppController appController = new AppController();
        appController.appView.run(args);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        numeroCol.setCellValueFactory(new PropertyValueFactory<>("numero"));
        nomeCol.setCellValueFactory(new PropertyValueFactory<>("nome"));
        tipo1Col.setCellValueFactory(new PropertyValueFactory<>("tipo1"));
        tipo2Col.setCellValueFactory(new PropertyValueFactory<>("tipo2"));

        tabela.setItems(loadAllPokemons());

        tabela.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSel, newSel) -> handlePokemonSelected(newSel));

        desabilitarCampos(true);
        desabilitarBotoes(false, true, true);
    }

    private void handlePokemonSelected(view.Pokemon pokemon) {
        if (pokemon != null) {
            idField.setText(Integer.toString(pokemon.getId()));
            numeroField.setText(Integer.toString(pokemon.getNumero()));
            nomeField.setText(pokemon.getNome());
            tipo1Field.setText(pokemon.getTipo1());
            tipo2Field.setText(pokemon.getTipo2());
        }
    }

    @FXML
    public void onAdicionarButtonAction() {
        tabela.getSelectionModel().select(-1);
        limparCampos();
        desabilitarCampos(false);
        desabilitarBotoes(true, false, false);
    }

    @FXML
    public void onSalvarButtonAction() {
        try {
            model.Pokemon pokemon = new model.Pokemon();
            pokemon.setNumero(Integer.parseInt(numeroField.getText()));
            pokemon.setNome(nomeField.getText());
            pokemon.setTipo1(tipo1Field.getText());
            pokemon.setTipo2(tipo2Field.getText());

            model.Pokemon salvo = pokemonRepo.create(pokemon);
            view.Pokemon pokemonView = modelToView(salvo);
            tabela.getItems().add(pokemonView);
            tabela.getSelectionModel().select(pokemonView);

            desabilitarCampos(true);
            desabilitarBotoes(false, true, true);
        } catch (Exception e) {
            new Alert(AlertType.ERROR, "Erro ao salvar: " + e.getMessage()).show();
        }
    }

    @FXML
    public void onCancelarButtonAction() {
        limparCampos();
        desabilitarCampos(true);
        desabilitarBotoes(false, true, true);
        tabela.getSelectionModel().select(-1);
    }

    private void desabilitarCampos(boolean desabilitado) {
        numeroField.setDisable(desabilitado);
        nomeField.setDisable(desabilitado);
        tipo1Field.setDisable(desabilitado);
        tipo2Field.setDisable(desabilitado);
    }

    private void desabilitarBotoes(boolean adicionar, boolean salvar, boolean cancelar) {
        adicionarButton.setDisable(adicionar);
        salvarButton.setDisable(salvar);
        cancelarButton.setDisable(cancelar);
    }

    private void limparCampos() {
        idField.setText("");
        numeroField.setText("");
        nomeField.setText("");
        tipo1Field.setText("");
        tipo2Field.setText("");
    }

    private view.Pokemon modelToView(model.Pokemon p) {
        return new view.Pokemon(
            p.getId(), p.getNumero(), p.getNome(), p.getTipo1(), p.getTipo2()
        );
    }

    private ObservableList<view.Pokemon> loadAllPokemons() {
        ObservableList<view.Pokemon> lista = FXCollections.observableArrayList();
        List<model.Pokemon> listaDb = pokemonRepo.loadAll();
        for (model.Pokemon p : listaDb) {
            lista.add(modelToView(p));
        }
        return lista;
    }
}
# Interface JavaFX com TableView e Formulário de Cadastro

Baseado no [Tutorial JavaFX CRUD](https://github.com/marceloakira/tutorials/blob/main/javafx-crud/README.md) apresentado em sala de aula, este documento descreve a criação de uma interface JavaFX que realiza as seguintes operações sobre a entidade **Pokemon** do projeto Pokédex:

- Listar os registros do banco de dados em uma **TableView**
- Criar um novo registro no banco de dados a partir de dados fornecidos através de um **formulário preenchido pelo usuário**

---

## 1. Estrutura de Pacotes

O projeto segue a arquitetura **MVC (Model-View-Controller)**, dividida em três pacotes:

- `model` — classes de entidade e acesso ao banco de dados
- `view` — interface gráfica (FXML + classe de visualização)
- `controller` — lógica de controle e eventos da interface

---

## 2. Camada Model

### 2.1. Classe `model.Pokemon`

Representa a entidade **Pokemon** no banco de dados, utilizando anotações do **ORMLite**:

```java
package model;

import com.j256.ormlite.table.DatabaseTable;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.field.DataType;

@DatabaseTable(tableName = "pokemon")
public class Pokemon {

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(dataType = DataType.INTEGER)
    private int numero;

    @DatabaseField(dataType = DataType.STRING)
    private String nome;

    @DatabaseField(dataType = DataType.STRING)
    private String tipo1;

    @DatabaseField(dataType = DataType.STRING)
    private String tipo2;

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTipo1() { return tipo1; }
    public void setTipo1(String tipo1) { this.tipo1 = tipo1; }

    public String getTipo2() { return tipo2; }
    public void setTipo2(String tipo2) { this.tipo2 = tipo2; }
}
```

### 2.2. Classe `model.Database`

Gerencia a conexão com o banco de dados SQLite via `JdbcConnectionSource`:

```java
package model;

import com.j256.ormlite.jdbc.JdbcConnectionSource;
import java.sql.SQLException;

public class Database {
    private String databaseName;
    private JdbcConnectionSource connection;

    public Database(String databaseName) {
        this.databaseName = databaseName;
    }

    public JdbcConnectionSource getConnection() throws SQLException {
        if (connection == null) {
            try {
                connection = new JdbcConnectionSource("jdbc:sqlite:" + databaseName);
            } catch (Exception e) {
                System.err.println(e.getClass().getName() + ": " + e.getMessage());
                System.exit(0);
            }
        }
        return connection;
    }

    public void close() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (Exception e) {
                System.err.println(e);
            }
        }
    }
}
```

### 2.3. Classe `model.PokemonRepositorio`

Responsável pelas operações CRUD da entidade `Pokemon`:

```java
package model;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.table.TableUtils;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PokemonRepositorio {
    private static Database database;
    private static Dao<Pokemon, Integer> dao;
    private List<Pokemon> loadedPokemons;
    private Pokemon loadedPokemon;

    public PokemonRepositorio(Database database) {
        PokemonRepositorio.setDatabase(database);
        loadedPokemons = new ArrayList<>();
    }

    public static void setDatabase(Database database) {
        PokemonRepositorio.database = database;
        try {
            dao = DaoManager.createDao(database.getConnection(), Pokemon.class);
            TableUtils.createTableIfNotExists(database.getConnection(), Pokemon.class);
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public Pokemon create(Pokemon pokemon) {
        try {
            int nrows = dao.create(pokemon);
            if (nrows == 0) throw new SQLException("Erro: objeto não salvo");
            this.loadedPokemon = pokemon;
            loadedPokemons.add(pokemon);
        } catch (SQLException e) {
            System.out.println(e);
        }
        return pokemon;
    }

    public List<Pokemon> loadAll() {
        try {
            this.loadedPokemons = dao.queryForAll();
            if (!loadedPokemons.isEmpty())
                this.loadedPokemon = loadedPokemons.get(0);
        } catch (SQLException e) {
            System.out.println(e);
        }
        return this.loadedPokemons;
    }
}
```

---

## 3. Camada View

### 3.1. Interface gráfica com Scene Builder (`view/app.fxml`)

A interface foi criada no **Scene Builder** utilizando o template *Basic Application*, com a seguinte estrutura de componentes:

- `VBox` raiz
  - `TableView` (fx:id=`tabela`) com colunas:
    - `TableColumn` fx:id=`idCol` — ID
    - `TableColumn` fx:id=`numeroCol` — Número
    - `TableColumn` fx:id=`nomeCol` — Nome
    - `TableColumn` fx:id=`tipo1Col` — Tipo 1
    - `TableColumn` fx:id=`tipo2Col` — Tipo 2
  - `GridPane` (formulário de cadastro)
    - `TextField` fx:id=`idField` — ID (somente leitura)
    - `TextField` fx:id=`numeroField` — Número
    - `TextField` fx:id=`nomeField` — Nome
    - `TextField` fx:id=`tipo1Field` — Tipo 1
    - `TextField` fx:id=`tipo2Field` — Tipo 2
  - `HBox` (botões)
    - `Button` fx:id=`adicionarButton` — Adicionar
    - `Button` fx:id=`salvarButton` — Salvar
    - `Button` fx:id=`cancelarButton` — Cancelar

O arquivo foi salvo em `view/app.fxml`. O controlador foi definido no Scene Builder como `controller.AppController`.

### 3.2. Classe `view.AppView`

Carrega o arquivo FXML e exibe a interface gráfica:

```java
package view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import java.io.File;
import java.net.URL;

public class AppView extends Application {
    private FXMLLoader loader;
    private URL url;

    public AppView() {
        this.loader = new FXMLLoader();
        try {
            this.url = new File("view/app.fxml").toURI().toURL();
        } catch (Exception e) {
            System.out.println("Erro na carga do FXML: " + e);
        }
        this.loader.setLocation(this.url);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        Pane pane = loader.<Pane>load();
        Scene scene = new Scene(pane);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Pokédex");
        primaryStage.show();
    }

    @Override
    public void stop() {
        System.exit(0);
    }

    public void run(String[] args) {
        Application.launch(args);
    }
}
```

### 3.3. Classe `view.Pokemon`

Representa a visualização da entidade na `TableView`, utilizando propriedades observáveis do JavaFX:

```java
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
```

> **Diferença importante:** ao contrário de `model.Pokemon`, os atributos aqui são do tipo `SimpleIntegerProperty` e `SimpleStringProperty` para que a `TableView` consiga observar e exibir os valores automaticamente.

---

## 4. Camada Controller

### 4.1. Classe `controller.AppController`

Controla a interação entre a interface gráfica e o banco de dados:

```java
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
```

---

## 5. Funcionamento da Interface

### Listagem (TableView)

Ao inicializar, o método `initialize` configura as colunas da `TableView` com `PropertyValueFactory`, associando cada coluna ao atributo correspondente de `view.Pokemon`. Em seguida, `loadAllPokemons()` consulta o repositório e preenche a tabela com todos os registros do banco.

### Cadastro (Formulário)

O fluxo de cadastro segue os seguintes passos:

1. Usuário clica em **Adicionar** → campos são habilitados e limpos
2. Usuário preenche os campos (Número, Nome, Tipo 1, Tipo 2)
3. Usuário clica em **Salvar** → um objeto `model.Pokemon` é criado, persistido no banco via `pokemonRepo.create()`, convertido para `view.Pokemon` e inserido na `TableView`
4. Usuário clica em **Cancelar** → campos são limpos e desabilitados sem salvar

---

## Referências

- [Tutorial JavaFX CRUD — Prof. Marcelo Akira](https://github.com/marceloakira/tutorials/blob/main/javafx-crud/README.md)
- [JavaFX: Trabalhando com TableView](https://medium.com/@antonio.gabriel/javafx-trabalhando-com-tableview-5cc1065babab)
- [ORMLite Documentation](https://ormlite.com/javadoc/ormlite-core/)

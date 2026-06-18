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
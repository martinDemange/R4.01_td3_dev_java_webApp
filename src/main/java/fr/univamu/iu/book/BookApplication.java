package fr.univamu.iu.book;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

import java.util.HashSet;
import java.util.Set;

@ApplicationPath("/api")
@ApplicationScoped
public class BookApplication extends Application {
    @Override
    public Set<Object> getSingletons() {
        Set<Object> set = new HashSet<>();

        // Création de la connection à la base de données et initialisation du service associé
        BookService service = null ;
        try{
//            BookRepositoryMariadb db = new BookRepositoryMariadb("jdbc:mariadb://mysql-alexexercices.alwaysdata.net/alexexercices_library_db", "alexexercices_library", "_gfE)W9gH4#y6.t");
            service = new BookService(openDbConnection());
        }
        catch (Exception e){
            System.err.println(e.getMessage());
        }

        // Création de la ressource en lui passant paramètre les services à exécuter en fonction
        // des différents endpoints proposés (i.e. requêtes HTTP acceptées)
        set.add(new BookResource(service));

        return set;
    }

    /**
     * Méthode appelée par l'API CDI pour injecter la connection à la base de données au moment de la création
     * de la ressource
     * @return un objet implémentant l'interface BookRepositoryInterface utilisée
     *          pour accéder aux données des livres, voire les modifier
     */
    @Produces
    private BookRepositoryInterface openDbConnection(){
        BookRepositoryMariadb db = null;

        try{
            db = new BookRepositoryMariadb("jdbc:mariadb://mysql-alexexercices.alwaysdata.net/alexexercices_library_db", "alexexercices_library", "_gfE)W9gH4#y6.t");
        }
        catch (Exception e){
            System.err.println(e.getMessage());
        }
        return db;
    }

    /**
     * Méthode permettant de fermer la connexion à la base de données lorsque l'application est arrêtée
     * @param bookRepo la connexion à la base de données instanciée dans la méthode @openDbConnection
     */
    private void closeDbConnection(@Disposes BookRepositoryInterface bookRepo ) {
        bookRepo.close();
    }


}
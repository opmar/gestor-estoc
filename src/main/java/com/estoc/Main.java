package com.estoc;

import com.estoc.db.Database;
import com.estoc.model.Article;
import com.estoc.model.EstocInsuficientException;
import com.estoc.model.Moviment;
import com.estoc.service.EstocService;

public class Main {

    public static void main(String[] args) {
        Database database = Database.enMemoria();   // Database.enFitxer("./data/estoc") per guardar-ho
        database.inicialitzarEsquema();
        EstocService servei = new EstocService(database);

        servei.donarDAlta(new Article("TAU-18", "Tauler 18 mm", 40, 10));
        servei.donarDAlta(new Article("PEU-01", "Peu metal.lic", 15, 20));
        servei.donarDAlta(new Article("FIX-05", "Cargol 5 mm (caixa)", 100, 30));
        servei.donarDAlta(new Article("LLU-02", "Llum LED", 8, 5));

        servei.registrarSortida("TAU-18", 25);
        servei.registrarSortida("FIX-05", 80);
        servei.registrarSortida("FIX-05", 5);
        servei.registrarEntrada("PEU-01", 10);

        try {
            servei.registrarSortida("PEU-01", 500);
        } catch (EstocInsuficientException e) {
            System.out.println("Error esperat -> " + e.getMessage());
        }


        System.out.println("\n== LLISTA D'ARTICLES ==");
        servei.llistarArticles().forEach(System.out::println);

        System.out.println("\n== Historial de FIX-05 ==");
        for (Moviment m : servei.historial("FIX-05")) {
            System.out.println(m);
        }

        System.out.println("\n== Total de sortides per article (JOIN + GROUP BY) ==");
        servei.totalSortidesPerArticle().forEach(System.out::println);

        System.out.println("\n== Articles amb 20 o mes unitats sortides (HAVING) ==");
        servei.articlesAmbSortidesAlMenys(20).forEach(System.out::println);

        System.out.println("\n== Sota el minim (SQL) ==");
        servei.articlesSotaMinim().forEach(System.out::println);

        System.out.println("\n== Sota el minim, mes urgents primer (streams) ==");
        servei.articlesSotaMinimOrdenatsPerFalta().forEach(System.out::println);

        System.out.println("\nUnitats totals en estoc: " + servei.unitatsTotalsEnEstoc());
    }
}

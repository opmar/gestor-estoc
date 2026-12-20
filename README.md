# Gestor d'estocs

Aplicació en Java per gestionar articles i moviments d'estoc, feta per practicar Java, JDBC/SQL i Git.

## Estructura
- model: Article, Moviment i les regles de negoci
- db: connexió a H2 i creació de les taules
- repository: accés a dades amb JDBC (PreparedStatement)
- service: operacions de negoci i transaccions
- Main: demostració

## Com executar-ho
- Demostració: executa com.estoc.Main
- Tests: mvn test (JUnit 5, H2 en memòria)

## Què mostra
Regles de negoci al model, transaccions JDBC, consultes SQL amb LEFT JOIN, GROUP BY i HAVING, informes amb streams i tests unitaris i d'integració.
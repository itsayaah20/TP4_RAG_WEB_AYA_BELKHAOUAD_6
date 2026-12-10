# Transparence sur l'utilisation de l'IA

Cette application Web (partie « web » du TP 4 - RAG) a été réalisée avec l'aide
d'un assistant IA (Claude).

## Comment l'IA a été utilisée
- Réutilisation et adaptation de l'application Web du TP 2 (JSF, backing bean, pages).
- Mise en place du RAG côté serveur : ingestion de 2 fichiers PDF, service
  `@ApplicationScoped`, client LLM par vue.
- Intégration de 2 fonctionnalités des tests : le routage entre les 2 PDF
  (`LanguageModelQueryRouter`) et la transformation de la question
  (`CompressingQueryTransformer`).
- Configuration Maven / Payara (`pom.xml`, `web.xml`, `beans.xml`) et logging.
- Aide au débogage et au nettoyage du code avant le rendu.

## Ma contribution
- J'ai exécuté et vérifié l'application moi-même avec ma propre clé d'API Gemini.
- Je comprends le rôle de chaque composant et je peux expliquer le fonctionnement
  du RAG, du routage et de la transformation de la question dans l'application.

*Section à adapter librement pour refléter précisément ton propre travail.*

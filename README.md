# TP 4 - Application Web RAG (Aya Belkhaouad, EMSI Rabat)

Reprise de l'application Web du TP 2 (Jakarta EE, JSF/PrimeFaces, Gemini), **enrichie avec le RAG**.

## Fonctionnalités RAG ajoutées (≥ 2, comme demandé)

- **2 fichiers PDF** pour le RAG : `rag.pdf` et `audit-rag-mcp.pdf` (voir
  [`LISEZMOI-documents.txt`](src/main/resources/LISEZMOI-documents.txt)).
- **Test 3 — Routage** : un `LanguageModelQueryRouter` choisit, pour chaque question, le PDF le plus pertinent.
- **Test 2 — Transformation de la question** : un `CompressingQueryTransformer` reformule les questions
  de suivi en tenant compte de l'historique de la conversation.

## Pré-requis

1. **JDK 25**, serveur **Payara 7** (Jakarta EE 11, Web Profile).
2. Variable d'environnement `GEMINI_KEY` = votre clé API Gemini.
3. Les 2 PDF (`rag.pdf`, `audit-rag-mcp.pdf`) sont déjà dans `src/main/resources`.

## Architecture

| Classe / fichier | Rôle |
|------------------|------|
| `RagService` (`@ApplicationScoped`) | Ingestion des 2 PDF **une seule fois** + construction du `RetrievalAugmentor` (routage + transformation). |
| `LlmClientRag` (`@Dependent`) | Un assistant avec **mémoire par conversation**, branché sur l'augmentor partagé. |
| `Bb` (`@Named @ViewScoped`) | Backing bean de la page (question / réponse / conversation). |
| `Assistant` | Interface `chat(String)` implémentée par AiServices. |
| `index.xhtml` | Page de chat (reprise du TP 2, titre et bandeau RAG adaptés). |

## Lancer

Build + déploiement sur Payara depuis IntelliJ, puis ouvrir l'application
(`index.xhtml`). Posez une première question puis une question de suivi pour voir
la transformation de la question ; posez des questions sur chacun des 2 PDF pour voir le routage.

## Git / GitHub

Commit initial du projet, puis commit + push après l'ajout de chaque fonctionnalité (comme demandé).

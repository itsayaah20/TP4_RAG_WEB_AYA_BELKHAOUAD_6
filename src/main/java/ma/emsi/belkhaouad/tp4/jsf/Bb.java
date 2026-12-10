package ma.emsi.belkhaouad.tp4.jsf;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import ma.emsi.belkhaouad.tp4.llm.LlmClientRag;

import java.io.Serializable;
import java.util.Arrays;

@Named
@ViewScoped
public class Bb implements Serializable {

    private String question;
    private String reponse;
    private StringBuilder conversation = new StringBuilder();

    @Inject
    private LlmClientRag llmClient;

    public Bb() {
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getReponse() {
        return reponse;
    }

    public void setReponse(String reponse) {
        this.reponse = reponse;
    }

    public String getConversation() {
        return conversation.toString();
    }

    public void setConversation(String conversation) {
        this.conversation = new StringBuilder(conversation);
    }

    public String getInfoRag() {
        return "RAG sur 2 fichiers PDF — fonctionnalités actives : "
                + "routage (LanguageModelQueryRouter) + transformation de la question (CompressingQueryTransformer).";
    }

    public String envoyer() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        if (question == null || question.isBlank()) {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Texte question vide", "Il manque le texte de la question"));
            return null;
        }
        try {
            this.reponse = llmClient.envoyerRequete(question);
            afficherConversation();
        } catch (Exception e) {
            this.reponse = "Erreur : " + e.getMessage();
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Problème de connexion avec l'API du LLM",
                    "Problème de connexion avec l'API du LLM" + e.getMessage() + "\n"
                            + Arrays.toString(e.getStackTrace()));
            facesContext.addMessage(null, message);
        }
        return null;
    }

    public String nouveauChat() {
        return "index";
    }

    private void afficherConversation() {
        this.conversation.append("== User:\n").append(question)
                .append("\n== Serveur:\n").append(reponse).append("\n");
    }
}

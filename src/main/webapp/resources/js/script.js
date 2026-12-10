function copierTexte(idElement, bouton) {
    var element = document.getElementById(idElement);
    if (!element) {
        return;
    }

    var confirmer = function () {
        if (!bouton) {
            return;
        }
        var texteInitial = bouton.dataset.texteInitial || bouton.textContent;
        bouton.dataset.texteInitial = texteInitial;
        bouton.textContent = "Copié ✓";
        bouton.classList.add("copie");
        setTimeout(function () {
            bouton.textContent = texteInitial;
            bouton.classList.remove("copie");
        }, 1500);
    };

    if (navigator.clipboard) {
        navigator.clipboard.writeText(element.value).then(confirmer);
    } else {
        element.select();
        document.execCommand("copy");
        confirmer();
    }
}

document.addEventListener("DOMContentLoaded", function () {
    var conversation = document.getElementById("form:conversation");
    if (conversation) {
        conversation.scrollTop = conversation.scrollHeight;
    }

    var question = document.getElementById("form:question");
    var envoyer = document.getElementById("form:envoyer");
    if (question && envoyer) {
        question.addEventListener("keydown", function (evenement) {
            if (evenement.ctrlKey && evenement.key === "Enter") {
                evenement.preventDefault();
                envoyer.click();
            }
        });
    }
});

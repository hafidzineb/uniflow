package com.universite.gestion.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tests d'API : on appelle les vrais endpoints HTTP (via MockMvc)
 * et on vérifie les codes de retour et le JSON renvoyé.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private long creer(String url, String corps) throws Exception {
        String reponse = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode noeud = json.readTree(reponse);
        return noeud.get("id").asLong();
    }

    private long creerEtudiant(String nom, String prenom, String email) throws Exception {
        return creer("/api/etudiants",
                "{\"nom\":\"" + nom + "\",\"prenom\":\"" + prenom + "\",\"email\":\"" + email + "\"}");
    }

    private long creerFormation(String code, int capacite) throws Exception {
        return creer("/api/formations",
                "{\"code\":\"" + code + "\",\"intitule\":\"Formation " + code + "\",\"capacite\":" + capacite + "}");
    }

    // ---------- Étudiants : CRUD ----------

    @Test
    void crudCompletDUnEtudiant() throws Exception {
        long id = creerEtudiant("Alaoui", "Sara", "sara@univ.ma");

        mvc.perform(get("/api/etudiants/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Alaoui"))
                .andExpect(jsonPath("$.prenom").value("Sara"));

        mvc.perform(put("/api/etudiants/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Alaoui\",\"prenom\":\"Sarah\",\"email\":\"sarah@univ.ma\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prenom").value("Sarah"))
                .andExpect(jsonPath("$.email").value("sarah@univ.ma"));

        mvc.perform(delete("/api/etudiants/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/etudiants/" + id)).andExpect(status().isNotFound());
    }

    // ---------- Validation des données ----------

    @Test
    void unEtudiantSansNomEstRefuseAvecUn400() throws Exception {
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"prenom\":\"Sara\",\"email\":\"sara@univ.ma\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Le nom est obligatoire"));
    }

    @Test
    void unEmailInvalideEstRefuseAvecUn400() throws Exception {
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Alaoui\",\"prenom\":\"Sara\",\"email\":\"pas-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("L'email n'est pas valide"));
    }

    @Test
    void uneFormationAvecCapaciteNulleEstRefusee() throws Exception {
        mvc.perform(post("/api/formations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"X\",\"intitule\":\"Test\",\"capacite\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La capacité doit être d'au moins 1 place"));
    }

    @Test
    void unEmailDejaUtiliseRenvoieUn409() throws Exception {
        creerEtudiant("Alaoui", "Sara", "sara@univ.ma");
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Autre\",\"prenom\":\"Nom\",\"email\":\"sara@univ.ma\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Cet email est déjà utilisé"));
    }

    @Test
    void unEtudiantInexistantRenvoieUn404() throws Exception {
        mvc.perform(get("/api/etudiants/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Étudiant 9999 introuvable"));
    }

    // ---------- Recherche ----------

    @Test
    void rechercheDesEtudiantsParNomEtParFormation() throws Exception {
        long sara = creerEtudiant("Alaoui", "Sara", "sara@univ.ma");
        creerEtudiant("Benali", "Karim", "karim@univ.ma");
        long devops = creerFormation("DEVOPS", 10);
        creer("/api/inscriptions", "{\"etudiantId\":" + sara + ",\"formationId\":" + devops + "}");

        mvc.perform(get("/api/etudiants").param("nom", "ben"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Benali"));

        mvc.perform(get("/api/etudiants").param("formation", "DEVOPS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Alaoui"));
    }

    // ---------- Formations et inscriptions ----------

    @Test
    void parcoursCompletDInscription() throws Exception {
        long sara = creerEtudiant("Alaoui", "Sara", "sara@univ.ma");
        long karim = creerEtudiant("Benali", "Karim", "karim@univ.ma");
        long cloud = creerFormation("CLOUD", 1);

        long inscription = creer("/api/inscriptions",
                "{\"etudiantId\":" + sara + ",\"formationId\":" + cloud + "}");

        // Deuxième inscription du même étudiant : refusée
        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"etudiantId\":" + sara + ",\"formationId\":" + cloud + "}"))
                .andExpect(status().isConflict());

        // Formation complète (capacité 1) : refusée
        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"etudiantId\":" + karim + ",\"formationId\":" + cloud + "}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("La formation est complète"));

        // Une formation qui a des inscriptions ne peut pas être supprimée
        mvc.perform(delete("/api/formations/" + cloud)).andExpect(status().isConflict());

        // Annulation de l'inscription
        mvc.perform(put("/api/inscriptions/" + inscription).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\":\"ANNULEE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ANNULEE"));

        mvc.perform(get("/api/formations/" + cloud + "/inscriptions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].etudiantNom").value("Alaoui"));
    }

    @Test
    void unCodeDeFormationDejaUtiliseRenvoieUn409() throws Exception {
        creerFormation("JAVA", 20);
        mvc.perform(post("/api/formations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"java\",\"intitule\":\"Autre\",\"capacite\":5}"))
                .andExpect(status().isConflict());
    }

    @Test
    void laDocumentationSwaggerEstDisponible() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("UniFlow API"));
    }
}

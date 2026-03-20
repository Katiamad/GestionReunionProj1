package fr.orleans.m1miage.projectws.projetServlet.controleur;

import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.*;
import fr.orleans.m1miage.projectws.projetServlet.modele.Proxy;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class Controleur extends HttpServlet {
    private static final String HOME = "home";
    private static final String AFFICHAGE = "affichage";
    private static final String VUE = "vue";
    private static final String MODIFIER = "modifier";
    private static final String MODAL = "modale";
    private static final String AFFICHAGE_UTILISATEUR = "tableau-de-bord";
    private static final String REUNION = "reunion";
    private static final String CRENEAU = "creneau";
    private static final String CHOIX_CRENEAU = "choix-creneau";
    private static final String MODIFIER_REUNION = "modifier-reunion";
    private static final String MODALE_REUNION = "modale-reunion";
    Proxy proxy = new Proxy();


    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String uri = req.getRequestURI();
        String[] parties = uri.split("/");
        String cleNavigation = parties[parties.length - 1];
        String destination = "/WEB-INF/pages/connexion.jsp";

        if (AFFICHAGE.equals(cleNavigation)) {
            String who = req.getParameter("who");

            switch (who) {
                case "etudiant":
                    Collection<EtudiantDTO> etus = null;
                    try {
                        etus = proxy.getEtudiants();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    req.setAttribute("etus", etus);
                    break;
                case "professeur":
                    Collection<ProfesseurDTO> profs = null;
                    try {
                        profs = proxy.getProfs();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    req.setAttribute("profs", profs);
                    break;

                case "maitredestage":
                    Collection<MaitreDeStageDTO> mds = null;
                    try {
                        mds = proxy.getMds();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    req.setAttribute("mds", mds);
                    break;
            }
            destination = "/WEB-INF/pages/homeadmin.jsp";

        } else if (AFFICHAGE_UTILISATEUR.equals(cleNavigation)) {
            String who = req.getParameter("who");
            UtilisateurDTO utilisateur = (UtilisateurDTO) req.getSession().getAttribute("utilisateur");
            System.out.println(utilisateur);
            if (utilisateur != null) {
                String id = utilisateur.getId();
                Collection<EtudiantDTO> etus = List.of();
                if (utilisateur.getRole() == RoleDTO.MAITRE_DE_STAGE) {
                    try {
                        etus = proxy.getEtusMds(id);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    req.setAttribute("etudiants", etus);
                } else if (utilisateur.getRole() == RoleDTO.PROFESSEUR || utilisateur.getRole() == RoleDTO.ADMIN) {
                    try {
                        etus = proxy.getEtusprof(id); // Récupère les étudiants pour ce professeur
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    req.setAttribute("etudiants", etus);
                }

                switch (who) {
                    case "etudiant":
                        req.setAttribute("etus", etus);
                        break;
                    case "reunions-planifiees":
                        Collection<ReunionDTO> reunionPlanDTOS = null;
                        try {
                            reunionPlanDTOS = proxy.getReunionsPlanifiees(id);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                        req.setAttribute("reunionsPlanifiees", reunionPlanDTOS);
                        break;
                    case "reunions-en-attente":
                        Collection<ReunionDTO> reunionAttDTOS = null;
                        try {
                            reunionAttDTOS = proxy.getReunionsEnAttente(id);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                        req.setAttribute("reunionsEnAttente", reunionAttDTOS);
                        break;
                    case "historique-reunions":
                        Collection<ReunionDTO> reunionHist = null;
                        try {
                            reunionHist = proxy.getHistoriqueReunions(id);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                        req.setAttribute("reunionsHistorique", reunionHist);
                        break;
                }
            }
            if (utilisateur.getRole() == RoleDTO.PROFESSEUR || utilisateur.getRole() == RoleDTO.ADMIN) {
                destination = "/WEB-INF/pages/homeprof.jsp";
            } else if (utilisateur.getRole() == RoleDTO.ETUDIANT) {
                destination = "/WEB-INF/pages/homeetu.jsp";
            } else if (utilisateur.getRole() == RoleDTO.MAITRE_DE_STAGE) {
                destination = "/WEB-INF/pages/homemds.jsp";
            }

        } else if (VUE.equals(cleNavigation)) {

            String idParam = req.getParameter("id");
            UtilisateurDTO user = null;
            try {
                user = proxy.getUserById(idParam);
                req.getSession().setAttribute("user", user);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            if (idParam != null) {

                switch (user.getRole()) {
                    case ETUDIANT -> {
                        try {
                            EtudiantDTO etudiant = proxy.getEtudiantById(idParam);
                            req.setAttribute("role", "ETUDIANT");
                            req.setAttribute("user", etudiant);
                            req.setAttribute("profs", proxy.getProfs());
                            req.setAttribute("mds", proxy.getMds());

                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    case PROFESSEUR, ADMIN -> {
                        try {
                            ProfesseurDTO prof = proxy.getProfesseurById(idParam);
                            req.setAttribute("role", "PROFESSEUR");
                            req.setAttribute("user", prof);
                            req.setAttribute("etusprof", proxy.getEtusprof(idParam));

                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    case MAITRE_DE_STAGE -> {
                        try {
                            MaitreDeStageDTO mds = proxy.getMDSById(idParam);
                            req.setAttribute("role", "MAITRE_DE_STAGE");
                            req.setAttribute("user", mds);
                            req.setAttribute("etusmds", proxy.getEtusMds(idParam));
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }

                destination = "/WEB-INF/pages/modifierutilisateur.jsp";
            }


        } else if ("creation".equals(cleNavigation)) {
            try {
                req.setAttribute("who", req.getParameter("who"));
                req.setAttribute("mds", this.proxy.getMds());
                req.setAttribute("professeurs", this.proxy.getProfs());
            } catch (InterruptedException var12) {
                throw new RuntimeException(var12);
            }

            destination = "/WEB-INF/pages/creation.jsp";
        } else if (MODAL.equals(cleNavigation)) {
            String id = req.getParameter("id");
            try {
                UtilisateurDTO user = proxy.getUserById(id);
                req.setAttribute("modal", user);
                switch (user.getRole()) {
                    case ETUDIANT:
                        EtudiantDTO etu = proxy.getEtudiantById(id);
                        req.setAttribute("etum", etu);
                        req.setAttribute("etus", proxy.getEtudiants());
                        req.setAttribute("mdsetum", etu.getMaitreDeStage());
                        req.setAttribute("profetum", etu.getProfesseur());
                        break;
                    case PROFESSEUR, ADMIN:
                        ProfesseurDTO prof = proxy.getProfesseurById(id);
                        req.setAttribute("profm", prof);
                        req.setAttribute("profs", proxy.getProfs());
                        req.setAttribute("etusprofm", proxy.getEtusprof(id));
                        break;
                    case MAITRE_DE_STAGE:
                        MaitreDeStageDTO mds = proxy.getMDSById(id);
                        req.setAttribute("etusmdsm", proxy.getEtusMds(id));
                        req.setAttribute("mdsm", mds);
                        req.setAttribute("mds", proxy.getMds());
                }

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            destination = "/WEB-INF/pages/homeadmin.jsp";

        } else if (REUNION.equals(cleNavigation)) {
            String id = req.getParameter("id");
            EtudiantDTO etu = null;
            try {
                etu = proxy.getEtudiantById(id);
                req.setAttribute("etu", etu);
                req.setAttribute("mdsetu", etu.getMaitreDeStage());
                req.setAttribute("profetu", etu.getProfesseur());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            destination = "/WEB-INF/pages/creationreunion.jsp";
        } else if (CRENEAU.equals(cleNavigation)) {
            String id = req.getParameter("id");
            ReunionDTO reunion = null;
            try {
                reunion = proxy.getReunionById(id);
                req.getSession().setAttribute("reunion", id);
                req.setAttribute("mds", reunion.getMaitreDeStage().getNom());
                req.setAttribute("prof", reunion.getProfesseur().getNom());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            destination = "/WEB-INF/pages/propcreneau.jsp";
        } else if (CHOIX_CRENEAU.equals(cleNavigation)) {
            String id = req.getParameter("id");
            UtilisateurDTO user = (UtilisateurDTO) req.getSession().getAttribute("utilisateur");
            try {
                ReunionDTO reunion = proxy.getReunionById(id);
                req.getSession().setAttribute("reunion", reunion);
                req.setAttribute("creneaux", proxy.getCreneauxReunion(id));

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if (user.getRole().equals(RoleDTO.PROFESSEUR)) {
                destination = "/WEB-INF/pages/homeprof.jsp";
            } else {
                destination = "/WEB-INF/pages/homemds.jsp";
            }
        } else if (HOME.equals(cleNavigation)) {
            UtilisateurDTO user = (UtilisateurDTO) req.getSession().getAttribute("utilisateur");
            String admin = req.getParameter("admin");
            System.out.println(admin + "   ADMINGLXSVJHVXJSHV");
            if (user == null) {
                String erreur = "Informations incorrectes";
                req.setAttribute("erreur", erreur);
                destination = "/WEB-INF/pages/connexion.jsp";
            } else {
                req.setAttribute("erreur", null);
                if (user.getRole() == RoleDTO.ADMIN && Objects.equals(admin, "false")) {
                    destination = "/WEB-INF/pages/homeprof.jsp";
                } else if (user.getRole() == RoleDTO.ADMIN && Objects.equals(admin, "true")) {
                    destination = "/WEB-INF/pages/homeadmin.jsp";
                }
            }
        } else if (MODIFIER_REUNION.equals(cleNavigation)) {
            String id = req.getParameter("id");
            if (id != null) {
                try {
                    ReunionDTO reu = proxy.getReunionById(id);
                    req.setAttribute("reunion", reu);
                    destination = "/WEB-INF/pages/modifierreunion.jsp";
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        } else if (MODALE_REUNION.equals(cleNavigation)) {
            String reuid = req.getParameter("id");
            List<CreneauDTO> creneaux;
            UtilisateurDTO user = (UtilisateurDTO) req.getSession().getAttribute("utilisateur");
            try {
                ReunionDTO reu = proxy.getReunionById(reuid);
                req.setAttribute("modalereu", reu);
                req.setAttribute("profreu", reu.getProfesseur().getNom());
                req.setAttribute("mdsreu", reu.getMaitreDeStage().getNom());
                req.setAttribute("etureu", reu.getEtudiant().getNom());
                if (reu.getEtat().equals(EtatReunion.ATTENTE_VALIDATION)) {
                    if (user.getRole().equals(RoleDTO.MAITRE_DE_STAGE) && !reu.getChoixMds().isEmpty()) {
                        creneaux = reu.getChoixMds();
                        req.setAttribute("choixcreneauxmds", creneaux);
                    } else if ((user.getRole().equals(RoleDTO.PROFESSEUR)|| user.getRole().equals(RoleDTO.ADMIN))&& !reu.getChoixProf().isEmpty()) {
                        creneaux = reu.getChoixProf();
                        req.setAttribute("choixcreneauxprof", creneaux);
                    }

                }
                if (user.getRole().equals(RoleDTO.MAITRE_DE_STAGE)) {
                    destination = "/WEB-INF/pages/homemds.jsp";
                } else if (user.getRole().equals(RoleDTO.PROFESSEUR) || user.getRole().equals(RoleDTO.ADMIN) ) {
                    destination = "/WEB-INF/pages/homeprof.jsp";
                } else if (user.getRole().equals(RoleDTO.ETUDIANT)) {
                    destination = "/WEB-INF/pages/homeetu.jsp";
                }


            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }


        }
        this.getServletContext().getRequestDispatcher(destination).forward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String uri = req.getRequestURI();
        String[] parties = uri.split("/");
        String cleNavigation = parties[parties.length - 1];
        String erreur;

        String destination = null;

        if (HOME.equals(cleNavigation)) {
            try {
                Map<String,Object> map = proxy.connexion(req.getParameter("email"), req.getParameter("password"));

                UtilisateurDTO user= (UtilisateurDTO) map.get("user");
                String token = (String) map.get("token");

                if (user == null) {
                    erreur = "Informations incorrectes";
                    req.setAttribute("erreur", erreur);
                    destination = "/WEB-INF/pages/connexion.jsp";
                } else {
                    req.setAttribute("erreur", null);
                    req.getSession().setAttribute("utilisateur", user);
                    req.getSession().setAttribute("token",token);
                    if (user.getRole() == RoleDTO.ETUDIANT) {
                        destination = "/WEB-INF/pages/homeetu.jsp";
                    } else if (user.getRole() == RoleDTO.ADMIN) {
                        req.setAttribute("etudiants", null);
                        req.setAttribute("professeurs", null);
                        req.setAttribute("mds", null);
                        destination = "/WEB-INF/pages/homeadmin.jsp";
                    } else if (user.getRole() == RoleDTO.PROFESSEUR) {
                        destination = "/WEB-INF/pages/homeprof.jsp";
                    } else if (user.getRole() == RoleDTO.MAITRE_DE_STAGE) {
                        destination = "/WEB-INF/pages/homemds.jsp";
                    }

                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

        } else if (MODIFIER.equals(cleNavigation)) {
            UtilisateurDTO user = (UtilisateurDTO) req.getSession().getAttribute("user");
            switch (user.getRole()) {
                case PROFESSEUR:
                    try {
                        proxy.modifierProf(req.getParameter("id"), req.getParameter("nom"), req.getParameter("email"), req.getParameter("motDePasse"));

                        destination = "/WEB-INF/pages/homeadmin.jsp";
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    break;
                case ADMIN:
                    try {
                        proxy.modifierProf(req.getParameter("id"), req.getParameter("nom"), req.getParameter("email"), req.getParameter("motDePasse"));

                        destination = "/WEB-INF/pages/connexion.jsp";
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    break;
                case MAITRE_DE_STAGE:
                    try {
                        proxy.modifierMds(req.getParameter("id"), req.getParameter("nom"), req.getParameter("email"), req.getParameter("motDePasse"), req.getParameter("entreprise"));

                        destination = "/WEB-INF/pages/homeadmin.jsp";
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    break;
                case ETUDIANT:
                    try {
                        proxy.modifierEtudiant(req.getParameter("id"), req.getParameter("nom"), req.getParameter("email"), req.getParameter("mdsId"), req.getParameter("profId"), req.getParameter("motDePasse"));

                        destination = "/WEB-INF/pages/homeadmin.jsp";
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    break;
            }

        } else if ("enregistrement".equals(cleNavigation)) {
            try {
                String who = req.getParameter("who");
                String nom = req.getParameter("nom");
                String email = req.getParameter("email");
                String motDePasse = req.getParameter("motDePasse");
                RoleDTO role = null;

                req.setAttribute("who", who);
                switch (who) {
                    case "etudiant":
                        EtudiantDTO etudiant = new EtudiantDTO();
                        etudiant.setNom(nom);
                        etudiant.setEmail(email);
                        etudiant.setMotDePasse(motDePasse);
                        etudiant.setRole(RoleDTO.ETUDIANT);
                        String profId = req.getParameter("professeur");
                        String mdsId = req.getParameter("mds");
                        ProfesseurDTO prof = proxy.getProfesseurById(profId);
                        MaitreDeStageDTO mds = proxy.getMDSById(mdsId);
                        etudiant.setProfesseur(prof);
                        etudiant.setMaitreDeStage(mds);
                        if (proxy.ajouterNouveauEtudiant(etudiant) == null) {
                            erreur = "email déja pris";
                            req.setAttribute("erreur", erreur);
                            req.setAttribute("userd", etudiant);
                            req.setAttribute("mds", this.proxy.getMds());
                            req.setAttribute("professeurs", this.proxy.getProfs());
                            destination = "/WEB-INF/pages/creation.jsp";
                        } else {
                            String targetURL = "http://localhost:8080/altmeeting/affichage?who=etudiant";
                            resp.sendRedirect(targetURL);
                        }
                        break;
                    case "professeur":
                        ProfesseurDTO profe = new ProfesseurDTO();
                        profe.setNom(nom);
                        profe.setEmail(email);
                        profe.setMotDePasse(motDePasse);
                        profe.setRole(RoleDTO.PROFESSEUR);
                        if (proxy.ajouterNouveauProfesseur(profe) == null) {
                            erreur = "email déja pris";
                            req.setAttribute("erreur", erreur);
                            req.setAttribute("userd", profe);
                            destination = "/WEB-INF/pages/creation.jsp";
                        } else {
                            String targetURL = "http://localhost:8080/altmeeting/affichage?who=professeur";
                            resp.sendRedirect(targetURL);
                        }
                        break;
                    case "maitredestage":
                        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO();
                        maitreDeStage.setNom(nom);

                        maitreDeStage.setEmail(email);
                        maitreDeStage.setMotDePasse(motDePasse);
                        maitreDeStage.setEntreprise(req.getParameter("entreprise"));
                        maitreDeStage.setRole(RoleDTO.MAITRE_DE_STAGE);
                        if (proxy.ajouterNouveauMaitreDeStage(maitreDeStage) == null) {
                            erreur = "email déja pris";
                            req.setAttribute("erreur", erreur);
                            req.setAttribute("userd", maitreDeStage);
                        } else {
                            String targetURL = "http://localhost:8080/altmeeting/affichage?who=maitredestage";
                            resp.sendRedirect(targetURL);
                        }
                }
                /*String targetURL = "http://localhost:8080/appli/affichage?who=" + who;
                resp.sendRedirect(targetURL);*/


            } catch (Exception var27) {
                throw new RuntimeException(var27);
            }
        } else if (REUNION.equals(cleNavigation)) {
            String idEtus = req.getParameter("idetu");
            UtilisateurDTO prof = (UtilisateurDTO) req.getSession().getAttribute("utilisateur");

            String sujet = req.getParameter("sujet");
            String commentaire = req.getParameter("commentaire");
            String lieu = req.getParameter("lieu");

                try {
                    EtudiantDTO etudiant = proxy.getEtudiantById(idEtus);
                    ProfesseurDTO professeur = proxy.getProfesseurById(prof.getId());
                    MaitreDeStageDTO maitreDeStage = etudiant.getMaitreDeStage();

                    ReunionDTO reunion = new ReunionDTO();
                    reunion.setProfesseur(professeur);
                    reunion.setMaitreDeStage(maitreDeStage);
                    reunion.setCommentaire(commentaire);
                    reunion.setLieu(lieu);
                    reunion.setEtudiant(etudiant);
                    reunion.setSujet(sujet);
                    proxy.ajouterReunion(reunion);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                destination = "/WEB-INF/pages/homeprof.jsp";

        } else if (CRENEAU.equals(cleNavigation)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            LocalDateTime creneau1 = LocalDateTime.parse(req.getParameter("creneau1"), formatter);
            LocalDateTime creneau2 = LocalDateTime.parse(req.getParameter("creneau2"), formatter);
            LocalDateTime creneau3 = LocalDateTime.parse(req.getParameter("creneau3"), formatter);

            try {
                proxy.ajouterCreneauReunion((String) req.getSession().getAttribute("reunion"), creneau1, creneau2, creneau3);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            destination = "/WEB-INF/pages/homeetu.jsp";
        } else if (CHOIX_CRENEAU.equals(cleNavigation)) {
            ReunionDTO reunion = (ReunionDTO) req.getSession().getAttribute("reunion");
            UtilisateurDTO user = (UtilisateurDTO) req.getSession().getAttribute("utilisateur");
            String[] choix = req.getParameterValues("options");
            try {
                proxy.enregistrerChoix(reunion, user, List.of(choix));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
           /* if (user.getRole() == RoleDTO.PROFESSEUR) {
                destination = "/WEB-INF/pages/homeprof.jsp";
            } else if (user.getRole() == RoleDTO.MAITRE_DE_STAGE) {
                destination = "/WEB-INF/pages/homemds.jsp";
            }*/
            String targetURL = "http://localhost:8080/altmeeting/tableau-de-bord?who=reunions-en-attente";
            resp.sendRedirect(targetURL);


        } else if (MODIFIER_REUNION.equals(cleNavigation)) {
            try {
                proxy.modifierReunion(req.getParameter("id"), req.getParameter("sujet"), req.getParameter("commentaire"), req.getParameter("lieu"));
                destination = "/WEB-INF/pages/homeprof.jsp";
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }
        if (destination != null) {
            this.getServletContext().getRequestDispatcher(destination).forward(req, resp);
        }

    }

    /*
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Récupérer l'ID de la ressource à supprimer depuis les paramètres
        String id = req.getParameter("id");

        // Vérifier que l'ID est valide
        if (id == null || id.trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400 Bad Request
            resp.getWriter().write("Erreur : ID manquant ou invalide pour la suppression.");
            return;
        }

        try {
            // Appeler le proxy ou une méthode pour supprimer la ressource
            boolean success = proxy.deleteEtudiant(id);

            if (success) {
                resp.setStatus(HttpServletResponse.SC_OK); // 200 OK
                resp.getWriter().write("Utilisateur supprimé avec succès.");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND); // 404 Not Found
                resp.getWriter().write("Erreur : Utilisateur introuvable avec l'ID fourni.");
            }
        } catch (IllegalArgumentException e) {
            // Cas où l'ID est mal formé ou invalide pour le proxy
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400 Bad Request
            resp.getWriter().write("Erreur : " + e.getMessage());
        } catch (Exception e) {
            // Gestion générale des erreurs
            e.printStackTrace(); // Log des erreurs pour le développeur
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR); // 500 Internal Server Error
            resp.getWriter().write("Erreur serveur lors de la suppression : " + e.getMessage());
        }
    }*/


}

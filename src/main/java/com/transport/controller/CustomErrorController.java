package com.transport.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model, 
                            @RequestParam(value = "access-denied", required = false) String accessDenied) {
        
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Integer statusCode = null;
        
        if (status != null) {
            statusCode = Integer.valueOf(status.toString());
        }
        
        String errorMessage = (String) request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        String requestUri = (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        
        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("requestUri", requestUri);
        
        // Gestion spécifique des erreurs d'accès refusé
        if (accessDenied != null || (statusCode != null && statusCode == HttpStatus.FORBIDDEN.value())) {
            model.addAttribute("errorTitle", "Accès refusé");
            model.addAttribute("errorDescription", "Vous n'avez pas les permissions nécessaires pour accéder à cette page.");
            return "error/error";
        }
        
        // Gestion des autres erreurs
        if (statusCode != null) {
            switch (statusCode) {
                case 404:
                    model.addAttribute("errorTitle", "Page non trouvée");
                    model.addAttribute("errorDescription", "La page que vous recherchez n'existe pas.");
                    break;
                case 500:
                    model.addAttribute("errorTitle", "Erreur interne du serveur");
                    model.addAttribute("errorDescription", "Une erreur s'est produite sur le serveur.");
                    break;
                case 403:
                    model.addAttribute("errorTitle", "Accès interdit");
                    model.addAttribute("errorDescription", "Vous n'êtes pas autorisé à accéder à cette ressource.");
                    break;
                default:
                    model.addAttribute("errorTitle", "Erreur " + statusCode);
                    model.addAttribute("errorDescription", "Une erreur s'est produite.");
                    break;
            }
        } else {
            model.addAttribute("errorTitle", "Erreur");
            model.addAttribute("errorDescription", "Une erreur inattendue s'est produite.");
        }
        
        return "error/error";
    }
}

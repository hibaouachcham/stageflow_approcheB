package ma.stageflow.web.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/accueil")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("login", authentication.getName());
        model.addAttribute("role", authentication.getAuthorities().stream()
                .findFirst().map(authority -> authority.getAuthority()).orElse(""));
        return "accueil";
    }
}

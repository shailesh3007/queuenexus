package io.queuenexus.platform;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class PlatformPages {
    @GetMapping("/platform/login")
    String login(HttpServletRequest request, Model model) {
        model.addAttribute("platformCsrf",request.getAttribute(PlatformSecurity.PlatformFilter.CSRF));
        return "platform-login";
    }
    @GetMapping({"/platform", "/platform/clients"})
    String home(HttpServletRequest request, Model model) {
        model.addAttribute("platformCsrf",request.getAttribute(PlatformSecurity.PlatformFilter.CSRF));
        return "platform-home";
    }
    @GetMapping("/platform/password")
    String password(HttpServletRequest request,Model model) {
        model.addAttribute("platformCsrf",request.getAttribute(PlatformSecurity.PlatformFilter.CSRF));
        return "platform-password";
    }
}

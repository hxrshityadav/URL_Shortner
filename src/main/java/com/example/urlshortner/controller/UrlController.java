package com.example.urlshortner.controller;

import com.example.urlshortner.service.UrlShortenerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Controller
public class UrlController {

    private final UrlShortenerService urlShortenerService;

    public UrlController(UrlShortenerService urlShortenerService) {
        this.urlShortenerService = urlShortenerService;
    }

    @GetMapping("/")
    public String home(Model model) {
        if (!model.containsAttribute("urlInput")) {
            model.addAttribute("urlInput", "");
        }
        model.addAttribute("recentUrls", urlShortenerService.listRecent(10));
        return "index";
    }

    @PostMapping("/shorten")
    public String shortenUrl(@RequestParam("url") String url, RedirectAttributes redirectAttributes) {
        String trimmedUrl = url == null ? "" : url.trim();
        redirectAttributes.addFlashAttribute("urlInput", trimmedUrl);

        if (!urlShortenerService.isValidUrl(trimmedUrl)) {
            redirectAttributes.addFlashAttribute("error", "Please enter a valid URL (example: https://example.com)");
            return "redirect:/";
        }

        String code = urlShortenerService.createShortCode(trimmedUrl);
        String shortUrl = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/s/")
                .path(code)
                .toUriString();

        redirectAttributes.addFlashAttribute("shortUrl", shortUrl);
        redirectAttributes.addFlashAttribute("originalUrl", trimmedUrl);
        return "redirect:/";
    }

    @GetMapping("/s/{code}")
    public String redirectToOriginal(@PathVariable String code, Model model) {
        return urlShortenerService.resolveUrl(code)
                .map(destination -> "redirect:" + destination)
                .orElseGet(() -> {
                    model.addAttribute("code", code);
                    return "not-found";
                });
    }
}

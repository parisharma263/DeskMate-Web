package com.pari.deskmate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String index() {
        return "redirect:/dashboard";
    }

    @GetMapping("/auth")
    public String auth() {
        return "auth";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/boards")
    public String boards() {
        return "boards";
    }

    @GetMapping("/board")
    public String board() {
        return "board";
    }

    @GetMapping("/notes")
    public String notes() {
        return "notes";
    }

    @GetMapping("/todos")
    public String todos() {
        return "todos";
    }
}

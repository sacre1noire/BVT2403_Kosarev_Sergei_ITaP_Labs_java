package org.example.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ByeController {

    @GetMapping({"/goodbye", "/bye"})
    public String sayBye() {
        return "До свидания, Spring Boot!";
    }
}

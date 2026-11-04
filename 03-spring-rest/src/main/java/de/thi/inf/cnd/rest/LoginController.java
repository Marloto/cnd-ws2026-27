package de.thi.inf.cnd.rest;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class LoginController {

    // Beispiel für Login-Endpunkt, der mit Rest-Controller umgesetzt wird in Spring
    // aber kein REST ist.
    @PostMapping("/login")
    public void doLogin(@RequestParam String username, @RequestParam String password) {
        // ...
    }
}

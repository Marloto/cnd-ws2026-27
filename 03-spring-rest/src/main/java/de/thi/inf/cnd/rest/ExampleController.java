package de.thi.inf.cnd.rest;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/* Markiert die Klasse als HTTP-verarbeitende Klasse, Spring Boot würde
 * bestimmte Anfragen hierhin senden
 * Ziel: GET /api/vehicles/<id>
 */
@RestController
@RequestMapping("/api")
public class ExampleController {
    @GetMapping("/hello") // Pfad: /api/hello
    public String doSomething() {
        return "Hello World!";
    }

    @GetMapping("/hello2/{name}")
    public String doSomethingElse(@PathVariable String name) {
        String resp = "Hello " + name + "!";
        return resp;
    }

    @PostMapping("/hello3")
    public String doSomethingElsePost(@RequestBody String body) {
        return "Test: " + body;
    }

    // JSON?!
    @PostMapping("/hello4")
    public Example doSomethingElseWithJson(@RequestBody Example body) {
        Example resp = new Example("Test: " + body.getMsg());
        return resp;
    }

    // Wenn Listen -> List<Example> als Return
    // Sie können PathVariable und RequestBody kombinieren

    @GetMapping("/error")
    public String doSomethingWrong() {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}

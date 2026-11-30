package cat.politecnicllevant.holaspring.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HolaController {

    @GetMapping("/hola")
    public String hola() {
        return "hello world!!!";
    }

    @GetMapping("/adeu")
    public String adeu() {
        return "adeu";
    }
}

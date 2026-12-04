package cat.politecnicllevant.holaspring.controller;

import cat.politecnicllevant.holaspring.model.Car;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/car")
public class CarController {

    @GetMapping()
    public Car cotxo() {
        Car uniqueCar = new Car(1, "Toyota yaris", 4);
        return uniqueCar;
    }

    @DeleteMapping("/{id}/{nom}")
    public void deleteById(@PathVariable int id, @PathVariable(name = "nom") String student) {
        System.out.println(id);
        System.out.println(student);
    }

    @GetMapping("/dues/{llinatge}")
    public void algo(@PathVariable String llinatge, @RequestParam Integer edat){
        System.out.println(llinatge);
        System.out.println(edat);
    }

    @GetMapping("/saluda")
    public ResponseEntity<String> saludo() {
        return ResponseEntity.status(HttpStatus.OK).body("Hola que tal");
        //return ResponseEntity.notFound().build();
    }

    @PostMapping()
    public ResponseEntity<Car> nou(@RequestBody Car car) {
        System.out.println(car);

        Car newCar = car;
        newCar.setId(8);

        URI uriNewCar = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand().toUri();

        return ResponseEntity.created(uriNewCar).body(newCar);
    }
}

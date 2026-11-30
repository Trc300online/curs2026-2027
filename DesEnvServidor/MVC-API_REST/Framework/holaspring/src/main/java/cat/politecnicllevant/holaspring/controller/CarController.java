package cat.politecnicllevant.holaspring.controller;

import cat.politecnicllevant.holaspring.model.Car;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/car")
public class CarController {

    @GetMapping()
    public Car cotxo() {
        Car uniqueCar = new Car("Toyota yaris", 4);
        return uniqueCar;
    }

    @DeleteMapping("/{id}/{alumne}")
    public void deleteById(@PathVariable int id, @PathVariable String alumne) {
        System.out.println(id);
        System.out.println(alumne);
    }
}

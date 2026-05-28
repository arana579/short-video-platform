@RestController
@RequestMapping("/user")
public class TestController {
    @GetMapping("/hello")
    public String hello() {
        return "Hello, User Service is working!";
    }
}
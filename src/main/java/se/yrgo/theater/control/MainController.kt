package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import se.yrgo.theater.CheckAvailabilityBackingBean

@Controller
class MainController {

    @GetMapping("/helloworld")
    fun helloWorld(): String {
        return "helloworld"
    }

    @GetMapping("/")
    fun index(model: Model): String {

        val bean = CheckAvailabilityBackingBean()

        model.addAttribute("bean", bean)

        return "seatBooking"
    }
}
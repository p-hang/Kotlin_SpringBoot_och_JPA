package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import se.yrgo.theater.CheckAvailabilityBackingBean
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.services.TheaterService

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService
) {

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
package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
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

    @PostMapping("/checkAvailability")
    fun checkAvailability(
        @ModelAttribute("bean") bean: CheckAvailabilityBackingBean
    ): String {

        val seat = theaterService.find(
            bean.selectedSeatNum,
            bean.selectedSeatRow
        )

        if (seat == null) {

            bean.result = "The selected seat does not exist."

        } else {

            val isFree = bookingService.isSeatFree(seat)

            if (isFree) {
                bean.result = "Seat ${seat.row}-${seat.num} is available."
            } else {
                bean.result = "Seat ${seat.row}-${seat.num} is already booked."
            }
        }

        return "seatBooking"
    }
}
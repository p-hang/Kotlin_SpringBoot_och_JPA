package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.CheckAvailabilityBackingBean
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.services.TheaterService

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
) {

    @GetMapping("/helloworld")
    fun helloWorld(): String {
        return "helloworld"
    }

    @GetMapping("/")
    fun homePage(model: Model): String {

        val bean = CheckAvailabilityBackingBean()

        model.addAttribute("bean", bean)

        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(
        @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
        model: Model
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
                bean.result = "Seat ${seat.seatRow}-${seat.num} is available."
            } else {
                bean.result = "Seat ${seat.seatRow}-${seat.num} is already booked."
            }
        }

        model.addAttribute("bean", bean)

        return "seatBooking"
    }

    @GetMapping("/bootstrap")
    fun createInitialData(model: Model): String {

        if (seatRepository.count() == 0L) {

            val seats = theaterService.getSeats()

            seatRepository.saveAll(seats)
        }

        return homePage(model)
    }
}
package se.yrgo.theater.services

import org.springframework.stereotype.Service
import se.yrgo.theater.domain.Seat
import java.math.BigDecimal

@Service
class TheaterService {

    private val seats = mutableListOf<Seat>()

    init {

        fun getPrice(row: Int, num: Int): BigDecimal {
            return when {
                row >= 14 -> BigDecimal("14.50")
                num <= 3 || num >= 34 -> BigDecimal("16.50")
                row == 1 -> BigDecimal("21.00")
                else -> BigDecimal("18.00")
            }
        }

        fun getDescription(row: Int, num: Int): String {
            return when {
                row == 15 -> "Back Row"
                row == 14 -> "Cheaper Seat"
                num <= 3 || num >= 34 -> "Restricted View"
                row <= 2 -> "Best View"
                else -> "Standard Seat"
            }
        }

        for (row in 1..15) {

            for (num in 1..36) {

                val seat = Seat(
                    seatRow = 'A' + row - 1,
                    num = num,
                    price = getPrice(row, num),
                    description = getDescription(row, num)
                )

                seats.add(seat)
            }
        }
    }

    fun find(num: Int, row: Char): Seat? {

        return seats.find {
            it.num == num && it.seatRow == row
        }
    }

    fun getSeats(): List<Seat> {
        return seats.toList()
    }
}
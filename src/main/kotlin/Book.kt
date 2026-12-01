import java.time.LocalDate

data class Book(
    val title: String,
    val author: String,
    val status: Status = Status.WANT_TO_READ,
    val tags: Set<String> = emptySet(),
    val addedAt: LocalDate = LocalDate.now(),
)

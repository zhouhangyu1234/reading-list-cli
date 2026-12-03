import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals

class CsvStoreTest {
    @Test
    fun loadReturnsEmptyListWhenFileIsMissing(
        @TempDir dir: Path,
    ) {
        val store = CsvStore(dir.resolve("missing.csv"))
        assertEquals(0, store.load().size())
    }

    @Test
    fun saveAndLoadRoundTripPreserveAllFields(
        @TempDir dir: Path,
    ) {
        val path = dir.resolve("books.csv")
        val store = CsvStore(path)
        val list = ReadingList()
        val book =
            Book(
                title = "Clean Code",
                author = "Robert Martin",
                status = Status.READING,
                tags = setOf("kotlin", "design"),
                addedAt = java.time.LocalDate.of(2026, 12, 3),
            )
        list.add(book)

        store.save(list)
        val loaded = store.load()

        assertEquals(1, loaded.size())
        assertEquals(book, loaded.get("Clean Code"))
    }

    @Test
    fun loadSkipsMalformedLines(
        @TempDir dir: Path,
    ) {
        val path = dir.resolve("books.csv")
        Files.write(
            path,
            listOf(
                "Broken;Line",
                "Good;Author;READ;kotlin;2026-12-03",
            ),
        )

        val loaded = CsvStore(path).load()

        assertEquals(1, loaded.size())
        assertEquals("Good", loaded.get("Good")?.title)
    }
}

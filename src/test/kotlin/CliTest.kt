import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CliTest {
    private val originalOut: PrintStream = System.out
    private lateinit var output: ByteArrayOutputStream

    @BeforeTest
    fun captureStdout() {
        output = ByteArrayOutputStream()
        System.setOut(PrintStream(output))
    }

    @AfterTest
    fun restoreStdout() {
        System.setOut(originalOut)
    }

    private fun printed(): String = output.toString("UTF-8")

    @Test
    fun addCommandParsesTagsAndWritesThemToCsv(
        @TempDir dir: Path,
    ) {
        val store = CsvStore(dir.resolve("books.csv"))
        val list = ReadingList()

        handleAdd(list, store, arrayOf("add", "Clean Code", "Robert Martin", "kotlin,design"))

        assertTrue(printed().contains("Added: Clean Code"))
        val saved = store.load().get("Clean Code")
        assertEquals(setOf("kotlin", "design"), saved?.tags)
        assertEquals(Status.WANT_TO_READ, saved?.status)
    }

    @Test
    fun addCommandRejectsIncompleteArguments(
        @TempDir dir: Path,
    ) {
        val store = CsvStore(dir.resolve("books.csv"))
        val list = ReadingList()

        handleAdd(list, store, arrayOf("add", "OnlyTitle"))

        assertTrue(printed().contains("Usage: add"))
        assertEquals(0, list.size())
        assertFalse(Files.exists(dir.resolve("books.csv")))
    }

    @Test
    fun addCommandReportsDuplicateTitle(
        @TempDir dir: Path,
    ) {
        val store = CsvStore(dir.resolve("books.csv"))
        val list = ReadingList()
        handleAdd(list, store, arrayOf("add", "Book", "Author"))

        handleAdd(list, store, arrayOf("add", "Book", "Other Author"))

        assertTrue(printed().contains("already exists"))
        assertEquals(1, list.size())
    }

    @Test
    fun markCommandRejectsInvalidStatus(
        @TempDir dir: Path,
    ) {
        val store = CsvStore(dir.resolve("books.csv"))
        val list = ReadingList()
        list.add(Book("Book", "Author"))

        handleMark(list, store, arrayOf("mark", "Book", "NOT_A_STATUS"))

        assertTrue(printed().contains("Invalid status"))
        assertEquals(Status.WANT_TO_READ, list.get("Book")?.status)
    }

    @Test
    fun markCommandPersistsValidStatus(
        @TempDir dir: Path,
    ) {
        val path = dir.resolve("books.csv")
        val store = CsvStore(path)
        val list = ReadingList()
        list.add(Book("Book", "Author"))

        handleMark(list, store, arrayOf("mark", "Book", "read"))

        assertTrue(printed().contains("Marked 'Book' as READ"))
        assertEquals(Status.READ, store.load().get("Book")?.status)
    }

    @Test
    fun listCommandFiltersByTag(
        @TempDir dir: Path,
    ) {
        val list = ReadingList()
        list.add(Book("KotlinBook", "A", tags = setOf("kotlin")))
        list.add(Book("OtherBook", "B", tags = setOf("other")))

        handleList(list, arrayOf("list", "--tag", "kotlin"))

        assertTrue(printed().contains("KotlinBook"))
        assertFalse(printed().contains("OtherBook"))
    }

    @Test
    fun emptyArgumentsPrintUsage() {
        main(emptyArray())
        assertTrue(printed().contains("Usage:"))
        assertTrue(printed().contains("add <title> <author> [tags...]"))
    }
}

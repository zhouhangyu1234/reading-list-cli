import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate

class CsvStore(
    private val path: Path,
) {
    fun load(): ReadingList {
        if (!Files.exists(path)) {
            return ReadingList()
        }
        val list = ReadingList()
        Files.readAllLines(path).forEach { line ->
            try {
                val p = line.split(";")
                val title = p[0]
                val author = p[1]
                val status = Status.valueOf(p[2])
                val tags =
                    if (p[3].isEmpty()) {
                        emptySet()
                    } else {
                        p[3].split(",").toSet()
                    }
                val date = LocalDate.parse(p[4])
                val book = Book(title, author, status, tags, date)
                list.add(book)
            } catch (_: Exception) {
                // Skip malformed lines.
            }
        }
        return list
    }

    fun save(list: ReadingList) {
        val lines =
            list.all().map { b ->
                "${b.title};${b.author};${b.status};${b.tags.joinToString(",")};${b.addedAt}"
            }
        Files.write(path, lines)
    }
}

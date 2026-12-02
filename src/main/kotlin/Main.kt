import java.nio.file.Path

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        printUsage()
        return
    }
    val store = CsvStore(Path.of("books.csv"))
    val readingList = store.load()
    when (args[0]) {
        "add" -> handleAdd(readingList, store, args)
        "list" -> handleList(readingList, args)
        "mark" -> handleMark(readingList, store, args)
        else -> {
            println("Unknown command: ${args[0]}")
            printUsage()
        }
    }
}

fun printUsage() {
    println("Usage:")
    println("  add <title> <author> [tags...]")
    println("  list [--tag <tag>]")
    println("  mark <title> <status>")
    println("Valid status: WANT_TO_READ, READING, READ")
}

fun handleAdd(
    list: ReadingList,
    store: CsvStore,
    args: Array<String>,
) {
    if (args.size < 3) {
        println("Usage: add <title> <author> [tags...]")
        return
    }
    val tags =
        if (args.size > 3) {
            args[3].split(",").toSet()
        } else {
            emptySet()
        }
    val book =
        Book(
            title = args[1],
            author = args[2],
            tags = tags,
        )
    val ok = list.add(book)
    if (ok) {
        store.save(list)
        println("Added: ${book.title}")
    } else {
        println("Error: a book titled '${book.title}' already exists.")
    }
}

fun handleList(
    list: ReadingList,
    args: Array<String>,
) {
    val books =
        if (args.size >= 3 && args[1] == "--tag") {
            list.listByTag(args[2])
        } else {
            list.all()
        }
    if (books.isEmpty()) {
        println("No books found.")
    } else {
        for (b in books) {
            val tagStr = b.tags.joinToString(",")
            println("${b.title} | ${b.author} | ${b.status} | $tagStr")
        }
    }
}

fun handleMark(
    list: ReadingList,
    store: CsvStore,
    args: Array<String>,
) {
    if (args.size < 3) {
        println("Usage: mark <title> <status>")
        return
    }
    val status: Status
    try {
        status = Status.valueOf(args[2].uppercase())
    } catch (_: IllegalArgumentException) {
        println("Invalid status. Valid status: WANT_TO_READ, READING, READ")
        return
    }
    val title = args[1]
    val ok = list.mark(title, status)
    if (ok) {
        store.save(list)
        println("Marked '$title' as $status")
    } else {
        println("Error: no book titled '$title'.")
    }
}

import java.util.HashSet
class ReadingList {
    private val byTitle: MutableMap<String, Book> = HashMap()
    private val byTag: MutableMap<String, MutableSet<Book>> = HashMap()

    fun add(book: Book): Boolean {
        if (byTitle.containsKey(book.title)) {
            return false
        }
        byTitle[book.title] = book
        for (tag in book.tags) {
            byTag.getOrPut(tag) { HashSet() }.add(book)
        }
        return true
    }

    fun get(title: String): Book? {
        return byTitle[title]
    }

    fun mark(title: String, status: Status): Boolean {
        val oldBook = byTitle[title] ?: return false
        val newBook = oldBook.copy(status = status)
        // Update the byTitle index
        byTitle[title] = newBook
        // Update the byTag index: remove the old book and add the new one
        for (tag in oldBook.tags) {
            val set = byTag[tag]
            set?.remove(oldBook)
            set?.add(newBook)
        }
        return true
    }

    fun listByTag(tag: String): List<Book> {
        return byTag[tag]?.toList() ?: emptyList()
    }

    fun all(): List<Book> {
        return byTitle.values.toList()
    }

    fun size(): Int {
        return byTitle.size
    }
}

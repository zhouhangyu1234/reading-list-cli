import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReadingListTest {
    @Test
    fun addStoresBookAndRejectsDuplicateTitle() {
        val list = ReadingList()
        val first = Book("Clean Code", "Robert Martin", tags = setOf("kotlin"))
        val duplicate = Book("Clean Code", "Someone Else")
        assertTrue(list.add(first))
        assertEquals(1, list.size())
        assertFalse(list.add(duplicate))
        assertEquals(1, list.size())
    }

    @Test
    fun getByTitleWorks() {
        val list = ReadingList()
        val book = Book("Harry", "J.K")
        list.add(book)
        val found = list.get("Harry")
        assertEquals("J.K", found?.author)
        assertNull(list.get("NoBook"))
    }

    @Test
    fun listByTagIndex() {
        val list = ReadingList()
        val b1 = Book("A", "a", tags = setOf("kotlin"))
        val b2 = Book("B", "b", tags = setOf())
        list.add(b1)
        list.add(b2)
        val res = list.listByTag("kotlin")
        assertEquals(1, res.size)
        assertEquals(0, list.listByTag("xxx").size)
    }

    @Test
    fun markSyncBothIndex() {
        val list = ReadingList()
        val book = Book("TestBook", "Me", tags = setOf("kotlin"))
        list.add(book)
        list.mark("TestBook", Status.READ)
        val got = list.get("TestBook")
        assertEquals(Status.READ, got?.status)
        val taggedList = list.listByTag("kotlin")
        assertEquals(Status.READ, taggedList[0].status)
    }

    @Test
    fun markNonExistReturnFalse() {
        val list = ReadingList()
        assertEquals(false, list.mark("GhostBook", Status.READ))
    }

    @Test
    fun allAndSizeMatch() {
        val list = ReadingList()
        list.add(Book("Book1", "A"))
        list.add(Book("Book2", "B"))
        assertEquals(2, list.all().size)
        assertEquals(2, list.size())
    }
}

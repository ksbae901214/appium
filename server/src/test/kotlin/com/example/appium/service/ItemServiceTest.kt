package com.example.appium.service

import com.example.appium.dto.CreateItemRequest
import com.example.appium.dto.UpdateItemRequest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ItemServiceTest {

    private lateinit var service: ItemService

    @BeforeEach
    fun setUp() {
        service = ItemService()
    }

    @Test
    fun `create item returns item with generated id`() {
        val request = CreateItemRequest(name = "Test Item", description = "A test", price = 9.99)
        val item = service.create(request)

        assertNotNull(item.id)
        assertEquals("Test Item", item.name)
        assertEquals("A test", item.description)
        assertEquals(9.99, item.price)
    }

    @Test
    fun `findAll returns items sorted by createdAt descending`() {
        service.create(CreateItemRequest(name = "First"))
        service.create(CreateItemRequest(name = "Second"))

        val items = service.findAll()

        assertEquals(2, items.size)
        assertEquals("Second", items[0].name)
        assertEquals("First", items[1].name)
    }

    @Test
    fun `findById returns item when exists`() {
        val created = service.create(CreateItemRequest(name = "Find Me"))

        val found = service.findById(created.id)

        assertNotNull(found)
        assertEquals("Find Me", found.name)
    }

    @Test
    fun `findById returns null when not exists`() {
        val found = service.findById("non-existent-id")

        assertNull(found)
    }

    @Test
    fun `update modifies existing item`() {
        val created = service.create(CreateItemRequest(name = "Original", price = 5.0))
        val request = UpdateItemRequest(name = "Updated", price = 10.0)

        val updated = service.update(created.id, request)

        assertNotNull(updated)
        assertEquals("Updated", updated.name)
        assertEquals(10.0, updated.price)
    }

    @Test
    fun `update returns null when item not exists`() {
        val result = service.update("non-existent", UpdateItemRequest(name = "New"))

        assertNull(result)
    }

    @Test
    fun `update preserves unchanged fields`() {
        val created = service.create(
            CreateItemRequest(name = "Original", description = "Desc", price = 5.0)
        )

        val updated = service.update(created.id, UpdateItemRequest(name = "New Name"))

        assertNotNull(updated)
        assertEquals("New Name", updated.name)
        assertEquals("Desc", updated.description)
        assertEquals(5.0, updated.price)
    }

    @Test
    fun `delete removes existing item`() {
        val created = service.create(CreateItemRequest(name = "Delete Me"))

        val deleted = service.delete(created.id)

        assertTrue(deleted)
        assertNull(service.findById(created.id))
    }

    @Test
    fun `delete returns false when item not exists`() {
        val deleted = service.delete("non-existent")

        assertTrue(!deleted)
    }

    @Test
    fun `deleteAll clears all items`() {
        service.create(CreateItemRequest(name = "One"))
        service.create(CreateItemRequest(name = "Two"))

        service.deleteAll()

        assertEquals(0, service.findAll().size)
    }
}

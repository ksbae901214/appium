package com.example.appium.e2e.pages

import io.appium.java_client.android.AndroidDriver
import org.openqa.selenium.By

class MainPage(driver: AndroidDriver) : BasePage(driver) {

    private val itemListId = findById("item_list")
    private val addButtonId = findById("btn_add")
    private val nameInputId = findById("input_name")
    private val descriptionInputId = findById("input_description")
    private val priceInputId = findById("input_price")
    private val saveButtonId = findById("btn_save")
    private val deleteButtonId = findById("btn_delete")
    private val itemTitleId = findById("item_title")

    fun tapAddButton() {
        waitAndClick(addButtonId)
    }

    fun enterItemName(name: String) {
        waitAndSendKeys(nameInputId, name)
    }

    fun enterItemDescription(description: String) {
        waitAndSendKeys(descriptionInputId, description)
    }

    fun enterItemPrice(price: String) {
        waitAndSendKeys(priceInputId, price)
    }

    fun tapSave() {
        waitAndClick(saveButtonId)
    }

    fun tapDelete() {
        waitAndClick(deleteButtonId)
    }

    fun getFirstItemTitle(): String =
        getText(itemTitleId)

    fun isItemListVisible(): Boolean =
        isElementPresent(itemListId)

    fun isItemTitlePresent(): Boolean =
        isElementPresent(itemTitleId)

    fun createItem(name: String, description: String = "", price: String = "0") {
        tapAddButton()
        enterItemName(name)
        if (description.isNotEmpty()) {
            enterItemDescription(description)
        }
        if (price != "0") {
            enterItemPrice(price)
        }
        tapSave()
    }
}

package com.vgb3.kstore.presentation.utils

import com.vgb3.kstore.domain.model.CardExpiry
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatterTest {
    @Test
    fun `should mask card number`() {
        val number = "12342345"
        val expected = "•••• ••••"

        val actual = formatCardNumber(number, masked = true)

        assertEquals(expected, actual)
    }

    @Test
    fun `should format visible card number`() {
        val number = "12342345"
        val expected = "1234 2345"

        val actual = formatCardNumber(number, masked = false)

        assertEquals(expected, actual)
    }

    @Test
    fun `should mask card number with incomplete last group`() {
        val number = "1234234534"
        val expected = "•••• •••• ••"

        val actual = formatCardNumber(number, masked = true)

        assertEquals(expected, actual)
    }

    @Test
    fun `should ignore non-digit characters in card number`() {
        val number = "1234fd2a345df"
        val expected = "1234 2345"

        val actual = formatCardNumber(number, masked = false)

        assertEquals(expected, actual)
    }

    @Test
    fun `should return empty string for empty card number`() {
        val number = ""
        val expected = ""

        val actual = formatCardNumber(number, masked = false)

        assertEquals(expected, actual)
    }

    @Test
    fun `should format card expiry with leading zeroes`() {
        val year = 8
        val month = 7
        val expiry = CardExpiry(month, year)
        val expected = "07/08"

        val actual = expiry.formatExpiry()

        assertEquals(expected, actual)
    }

    @Test
    fun `should format card expiry with two digit month and year`() {
        val year = 28
        val month = 11
        val expiry = CardExpiry(month, year)
        val expected = "11/28"

        val actual = expiry.formatExpiry()

        assertEquals(expected, actual)
    }

    @Test
    fun `should return uppercase initials for two words`() {
        val title = "foo bar"
        val expected = "FB"

        val actual = initialsForTitle(title)

        assertEquals(expected, actual)
    }

    @Test
    fun `should return single initial for one word`() {
        val title = "foo"
        val expected = "F"

        val actual = initialsForTitle(title)

        assertEquals(expected, actual)
    }

    @Test
    fun `should return only first two initials`() {
        val title = "foo bar baz"
        val expected = "FB"

        val actual = initialsForTitle(title)

        assertEquals(expected, actual)
    }

    @Test
    fun `should ignore extra white space`() {
        val title = "   foo  \t bar   "
        val expected = "FB"

        val actual = initialsForTitle(title)

        assertEquals(expected, actual)
    }

    @Test
    fun `should return empty string for blank title`() {
        val title = "    "
        val expected = ""

        val actual = initialsForTitle(title)

        assertEquals(expected, actual)
    }
}
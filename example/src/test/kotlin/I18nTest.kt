package com.example.i18n

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import io.github.octaviusframework.i18n.core.OctaviusI18n
import com.example.camp.i18n.CampTr

/**
 * End-to-end tests exercising the generated `Tr` / `CampTr` accessors against
 * both the English and Polish translation data, including plural forms and
 * cross-module composition.
 */
class I18nTest {

    @Test
    fun `test english translations`() {
        OctaviusI18n.currentLanguage = "en"

        assertEquals("Hail, Caesar", Tr.hail())
        assertEquals("Year 2779 from the founding of the City", Tr.year(2779))

        assertEquals("March!", Tr.Legion.Orders.march())
        assertEquals("1 cohort", Tr.Legion.cohort(1))
        assertEquals("5 cohorts", Tr.Legion.cohort(5))

        assertEquals("Marcus received 1 denarius", Tr.Legion.received(1, "Marcus"))
        assertEquals("Marcus received 5 denarii", Tr.Legion.received(5, "Marcus"))

        // Composition: the verb agrees with the legionaries, so they hold the sentence and the towers are passed in
        assertEquals(
            "1 legionary built 1 tower",
            Tr.Legion.Camp.built(1, Tr.Legion.Camp.towers(1))
        )
        assertEquals(
            "3 legionaries built 5 towers",
            Tr.Legion.Camp.built(3, Tr.Legion.Camp.towers(5))
        )

        // Submodule test via generic Tr
        assertEquals("The camp is fortified", Tr.Legion.Camp.fortified())

        // Submodule test via dedicated CampTr
        assertEquals("The camp is fortified", CampTr.Legion.Camp.fortified())
    }

    @Test
    fun `test polish translations`() {
        OctaviusI18n.currentLanguage = "pl"

        assertEquals("Witaj, Cezarze", Tr.hail())
        assertEquals("Rok 2779 od założenia Miasta", Tr.year(2779))

        assertEquals("Marsz!", Tr.Legion.Orders.march())
        assertEquals("1 kohorta", Tr.Legion.cohort(1))
        assertEquals("2 kohorty", Tr.Legion.cohort(2))
        assertEquals("5 kohort", Tr.Legion.cohort(5))

        assertEquals("Marcus otrzymał 1 denar", Tr.Legion.received(1, "Marcus"))
        assertEquals("Marcus otrzymał 3 denary", Tr.Legion.received(3, "Marcus"))
        assertEquals("Marcus otrzymał 5 denarów", Tr.Legion.received(5, "Marcus"))

        // Composition: "zbudował" agrees with one legionary, "zbudowało" with three or five
        assertEquals(
            "1 legionista zbudował 1 wieżę",
            Tr.Legion.Camp.built(1, Tr.Legion.Camp.towers(1))
        )
        assertEquals(
            "3 legionistów zbudowało 2 wieże",
            Tr.Legion.Camp.built(3, Tr.Legion.Camp.towers(2))
        )
        assertEquals(
            "5 legionistów zbudowało 10 wież",
            Tr.Legion.Camp.built(5, Tr.Legion.Camp.towers(10))
        )

        // Submodule test via generic Tr
        assertEquals("Obóz umocniony", Tr.Legion.Camp.fortified())

        // Submodule test via dedicated CampTr
        assertEquals("Obóz umocniony", CampTr.Legion.Camp.fortified())
    }

    @Test
    fun `test argument values are not treated as placeholders`() {
        OctaviusI18n.currentLanguage = "en"

        // An argument containing "{what}" or "{name}" is inserted as it is, not replaced by another argument
        assertEquals("{what} built towers", Tr.Legion.Camp.inscription(who = "{what}", what = "towers"))
        assertEquals("{name} arrived in Rome", Tr.Rome.arrived("female", "{name}"))
    }

    @Test
    fun `test a select chooses by a string, and a language that does not need it ignores it`() {
        OctaviusI18n.currentLanguage = "pl"
        assertEquals("Julia przybyła do Rzymu", Tr.Rome.arrived("female", "Julia"))
        assertEquals("Marcus przybył do Rzymu", Tr.Rome.arrived("male", "Marcus"))

        OctaviusI18n.currentLanguage = "en"
        assertEquals("Julia arrived in Rome", Tr.Rome.arrived("female", "Julia"))
        assertEquals("Marcus arrived in Rome", Tr.Rome.arrived(gender = "male", name = "Marcus"))
    }

    @Test
    fun `test a plural nested in a select, with an exact zero`() {
        OctaviusI18n.currentLanguage = "pl"
        assertEquals("Julia nikogo nie zaprosiła", Tr.Rome.invited(0, "female", "Julia"))
        assertEquals("Julia zaprosiła 1 senatora", Tr.Rome.invited(1, "female", "Julia"))
        assertEquals("Julia zaprosiła 3 senatorów", Tr.Rome.invited(3, "female", "Julia"))
        assertEquals("Marcus nikogo nie zaprosił", Tr.Rome.invited(0.0, "male", "Marcus"))
        assertEquals("Marcus zaprosił 5 senatorów", Tr.Rome.invited(5, "male", "Marcus"))
        assertEquals("Marcus zaprosił 1,5 senatora", Tr.Rome.invited(1.5, "male", "Marcus"))

        OctaviusI18n.currentLanguage = "en"
        assertEquals("Julia invited nobody", Tr.Rome.invited(0, "female", "Julia"))
        assertEquals("Julia invited 1 senator", Tr.Rome.invited(1, "female", "Julia"))
        assertEquals("Julia invited 2 senators", Tr.Rome.invited(2, "female", "Julia"))
    }

    @Test
    fun `test a count of any number type`() {
        OctaviusI18n.currentLanguage = "pl"
        assertEquals("Marcus otrzymał 3 denary", Tr.Legion.received(3L, "Marcus"))
        assertEquals("Marcus otrzymał 3 denary", Tr.Legion.received(3.toShort(), "Marcus"))
        // Beyond Int, the last digits still decide: 3 000 000 002 ends in 2, as 2 does
        assertEquals("Marcus otrzymał 3 000 000 002 denary", Tr.Legion.received(3_000_000_002L, "Marcus"))
        assertEquals("Marcus otrzymał 1,5 denara", Tr.Legion.received(1.5, "Marcus"))
        assertEquals("Marcus otrzymał 1,5 denara", Tr.Legion.received(1.5f, "Marcus"))

        // `=0` is used for exactly 0 in a language that has it, and the rule decides in one that does not
        OctaviusI18n.currentLanguage = "en"
        assertEquals("No cohorts", Tr.Legion.cohort(0))
        assertEquals("No cohorts", Tr.Legion.cohort(0.0))
        OctaviusI18n.currentLanguage = "pl"
        assertEquals("0 kohort", Tr.Legion.cohort(0))
    }

    @Test
    fun `test an ordinal takes the form of its place`() {
        OctaviusI18n.currentLanguage = "en"
        val places = listOf(1, 2, 3, 4, 11, 12, 13, 21, 22, 23, 101, 111).map { Tr.Circus.finished(place = it, name = "Diocles") }
        assertEquals(
            listOf("1st", "2nd", "3rd", "4th", "11th", "12th", "13th", "21st", "22nd", "23rd", "101st", "111th").map { "Diocles finished $it" },
            places,
        )

        // Polish writes an ordinal as the number and a full stop, so its rule names only `other`
        OctaviusI18n.currentLanguage = "pl"
        assertEquals("Scorpus zajął 2. miejsce", Tr.Circus.finished(2, "Scorpus"))
    }

    @Test
    fun `test a count is counted by the digits it prints`() {
        OctaviusI18n.currentLanguage = "en"
        assertEquals("1 cohort", Tr.Legion.cohort(1))
        assertEquals("1.0 cohorts", Tr.Legion.cohort(1.0))
        assertEquals("1.50 cohorts", Tr.Legion.cohort(java.math.BigDecimal("1.50")))
        OctaviusI18n.currentLanguage = "pl"
        assertEquals("1 kohorta", Tr.Legion.cohort(1))
        assertEquals("1,0 kohorty", Tr.Legion.cohort(1.0))
    }

    @Test
    fun `test a count is written in the number format of its language`() {
        OctaviusI18n.currentLanguage = "en"
        assertEquals("1,000 cohorts", Tr.Legion.cohort(1000))
        assertEquals("10,000.5 cohorts", Tr.Legion.cohort(10000.5))
        // Only a count is formatted: another argument is inserted as it prints
        assertEquals("Year 2779 from the founding of the City", Tr.year(2779))
        OctaviusI18n.currentLanguage = "pl"
        assertEquals("1000 kohort", Tr.Legion.cohort(1000))
        assertEquals("10 000,5 kohorty", Tr.Legion.cohort(10000.5))
    }

    @Test
    fun `test the current language's number format writes any number`() {
        OctaviusI18n.currentLanguage = "pl"
        assertEquals("12 500,5", Tr.numberFormat.format(12500.5))
        OctaviusI18n.currentLanguage = "en"
        assertEquals("12,500.5", Tr.numberFormat.format(12500.5))
        // A language with no file writes numbers as the one standing in for it
        OctaviusI18n.currentLanguage = "de"
        assertEquals("12,500.5", Tr.numberFormat.format(12500.5))
    }

    @Test
    fun `test an argument marked as a number is written in the language's format`() {
        OctaviusI18n.currentLanguage = "pl"
        assertEquals("Żołd w denarach: 12 500,5", Tr.Legion.pay(12500.5))
        OctaviusI18n.currentLanguage = "en"
        assertEquals("Pay in denarii: 12,500.5", Tr.Legion.pay(12500.5))
    }

    @Test
    fun `test a language code finds its file as a plural rule is found`() {
        for (code in listOf("pl", "PL", "pl-PL", "pl_PL", "PL-pl")) {
            OctaviusI18n.currentLanguage = code
            assertEquals("Witaj, Cezarze", Tr.hail(), code)
        }
        OctaviusI18n.currentLanguage = "plx"
        assertEquals("Hail, Caesar", Tr.hail())
    }

    @Test
    fun `test translations in another language leave the current one alone`() {
        OctaviusI18n.currentLanguage = "en"
        val polish = Tr.inLanguage("pl")
        assertEquals("Witaj, Cezarze", polish.hail())
        assertEquals("3 kohorty", polish.Legion.cohort(3))
        assertEquals("1,5", polish.numberFormat.format(1.5))
        assertEquals("Obóz umocniony", polish.Legion.Camp.fortified())
        assertEquals("Hail, Caesar", Tr.hail())
        assertEquals("en", OctaviusI18n.currentLanguage)

        // It keeps its language when the current one changes, and a language with no file takes the fallback
        OctaviusI18n.currentLanguage = "pl"
        assertEquals("Hail, Caesar", Tr.inLanguage("en").hail())
        assertEquals("Hail, Caesar", Tr.inLanguage("de").hail())
        OctaviusI18n.currentLanguage = "en"
        assertEquals("Witaj, Cezarze", polish.hail())
    }

    @Test
    fun `test every code that finds one language gives the same translations`() {
        assertSame(Tr.inLanguage("pl"), Tr.inLanguage("pl"))
        assertSame(Tr.inLanguage("pl"), Tr.inLanguage("pl-PL"))
        assertSame(Tr.inLanguage("en"), Tr.inLanguage("de"))
    }
}

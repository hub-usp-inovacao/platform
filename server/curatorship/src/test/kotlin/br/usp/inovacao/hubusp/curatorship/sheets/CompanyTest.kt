package br.usp.inovacao.hubusp.curatorship.sheets

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class CompanyTest {
    @Test
    fun `it is valid with parse of a valid row`() {
        val row: List<String?> = CompanyTestHelp.validRow
        val result = Company.fromRow(row)

        assertIs<Company>(result)
    }

    @Test
    fun `it is valid with a link to logo`() {
        val urlLogo = "https://api.automatedtests/url/to/logo.png"
        val company = valid.copy(logo = urlLogo)

        assertIs<Company>(company)
    }

    @Test
    fun `it is invalid without required name`() {
        assertFailsWith<ValidationException> {
            valid.copy(name = "")
        }
    }

    @Test
    fun `it is invalid without required cnpj`() {
        assertFailsWith<ValidationException> {
            valid.copy(cnpj = "")
        }
    }

    @Test
    fun `it is invalid without required incubated`() {
        assertFailsWith<ValidationException> {
            valid.copy(incubated = "")
        }
    }

    @Test
    fun `it is invalid without required year`() {
        assertFailsWith<ValidationException> {
            valid.copy(year = "")
        }
    }

    //ecosystems, address, corporate_name
    @Test
    fun `it is invalid without required ecosystems`() {
        assertFailsWith<ValidationException> {
            valid.copy(incubated = "Sim").copy(ecosystems = emptySet())
        }
    }

    @Test
    fun `it doesn't check ecosystems if it wasn't incubated`() {
        valid.copy(incubated = "Não").copy(ecosystems = emptySet())
    }

    @Test
    fun `it is invalid without required address city`() {
        assertFailsWith<ValidationException> {
            validAddress.copy(city = "")
        }
    }

    @Test
    fun `it is invalid without required corporateName`() {
        assertFailsWith<ValidationException> {
            valid.copy(corporateName = "")
        }
    }

    @Test
    fun `it is invalid with a malformed cnpj`() {
        val invalidCnpjs = listOf("123.123", "123.456.789-10", "12345678000130",
          "11.123.321/000120", "11123.321/0001-20", "11.123.321/0001-2")
        invalidCnpjs.forEach {
            assertFailsWith<ValidationException> {
                valid.copy(cnpj = it)
            }
        }
    }

    @Test
    fun `it is valid with a foreign indicator cnpj`() {
        val company = valid.copy(cnpj = "Exterior9")

        assertIs<Company>(company)
    }

    @Test
    fun `it is valid with an empty phone set`() {
        val company = valid.copy(phones = emptySet())

        assertIs<Company>(company)
    }

    @Test
    fun `it is invalid with invalid years`() {
        val invalidYears = listOf("dois mil", "124", "2999")

        invalidYears.forEach {
            assertFailsWith<ValidationException> {
                valid.copy(year = it)
            }
        }
    }

    @Test
    fun `it is invalid with invalid logo`() {
        assertFailsWith<ValidationException> {
            valid.copy(logo = "foo bar baz")
        }
    }

    @Test
    fun `it is invalid with invalid url`() {
        assertFailsWith<ValidationException> {
            valid.copy(url = "foo bar baz")
        }
    }

    @Test
    fun `it does not fail to parse when partners row is empty`() {
        val row: List<String?> = CompanyTestHelp.validRow
        val nullOffset = MutableList(30) { null }
        val rowWithNullPartners = row.subList(0, 33) + nullOffset + row.subList(62, row.size)

        val result = Company.fromRow(rowWithNullPartners)

        assertIs<Company>(result)
    }

    @Test
    fun `it does not fail when the partners list is empty`() {
        val company = valid.copy(partners = emptyList())

        assertIs<Company>(company)
    }

    @Test
    fun `it does not fail when the only partner has wrong unity`() {
        val partner = validPartner.copy(unity = "IME")
        val company = valid.copy(partners = listOf(partner))

        assertIs<Company>(company)
    }

    @Test
    fun `it does not fail when the only partner has wrong bond`() {
        val partner = validPartner.copy(bond = "James")
        val company = valid.copy(partners = listOf(partner))

        assertIs<Company>(company)
    }

    @Test
    fun `calculateSize returns the sheet value`() {
      assertEquals(setOf("EPP"), Company.calculateSize("EPP", null))
      assertEquals(setOf("EPP"), Company.calculateSize("  EPP ", null))
      assertEquals(setOf("Não Informado"), Company.calculateSize("", null))
      assertEquals(setOf("Não Informado"), Company.calculateSize(null, null))
      assertEquals(setOf("Unicórnio", "ME"), Company.calculateSize("ME", "Unicórnio"))
   }
    @Test
    fun `company size is read from the porte column`() {
        
        listOf("MEI", "ME", "EPP", "DEMAIS").forEach { size ->
            val row = CompanyTestHelp.VALID_COMPANY_RECORD
                .copy(companySize = setOf(size))
                .toRow()
    
            assertEquals(size, row[74])   // posição da coluna Porte (RFB) na planilha
    
            val company = Company.fromRow(row)
    
            assertEquals(setOf(size), company.companySize)
        }
    }
    
    @Test
    fun `company size keeps unicorn next to the porte`() {
        val row = CompanyTestHelp.VALID_COMPANY_RECORD
            .copy(companySize = setOf("Unicórnio", "EPP"))
            .toRow()
    
        val company = Company.fromRow(row)
    
        assertEquals(setOf("Unicórnio", "EPP"), company.companySize)
    }
    
    @Test
    fun `blank porte column becomes Não Informado`() {
        val row = CompanyTestHelp.VALID_COMPANY_RECORD.toRow().toMutableList()
        row[74] = ""
    
        val company = Company.fromRow(row)
    
        assertEquals(setOf("Não Informado"), company.companySize)
    }
    
    @Test
    fun `porte with surrounding spaces is trimmed`() {
        val row = CompanyTestHelp.VALID_COMPANY_RECORD.toRow().toMutableList()
        row[74] = "  EPP "
    
        val company = Company.fromRow(row)
    
        assertEquals(setOf("EPP"), company.companySize)
    }

    @Test
    fun `it creates a correct comercial company classification with cnae`() {
        val cnae = "46.00-0-00"
        val expectedClassification = validClassification.copy(
          major = "Comércio e Serviços",
          minor = "Comércio por Atacado, exceto Veículos Automotores e Motocicletas"
        )

        val calculatedClassification = CompanyClassification.classify(cnae)

        assertEquals(calculatedClassification, expectedClassification)
    }

    @Test
    fun `it creates a correct agricultural company classification with cnae`() {
        val cnae = "01.00-0-00"
        val expectedClassification = validClassification.copy(
          major = "Agricultura, Pecuária, Pesca e Extrativismo",
          minor = "Agricultura, Pecuária, Produção Florestal, Pesca e Aquicultura"
        )

        val calculatedClassification = CompanyClassification.classify(cnae)

        assertEquals(calculatedClassification, expectedClassification)
    }

    @Test
    fun `it creates an empty classification when used an invalid cnae`() {
        val invalidCnaes = listOf("", "89.00-0-00", "371.00-0-00")
        val expectedClassification = validClassification.copy(
          major = "",
          minor = ""
        )

        invalidCnaes.forEach {
            val calculatedClassification = CompanyClassification.classify(it)

            assertEquals(calculatedClassification, expectedClassification)
        }
    }

    private val valid = CompanyTestHelp.VALID_COMPANY_RECORD.copy()
    private val validAddress = CompanyTestHelp.VALID_ADDRESS_RECORD.copy()
    private val validPartner = CompanyTestHelp.VALID_PARTNER_RECORD.copy()
    private val validClassification = CompanyTestHelp.VALID_CLASSIFICATION_RECORD.copy()
}

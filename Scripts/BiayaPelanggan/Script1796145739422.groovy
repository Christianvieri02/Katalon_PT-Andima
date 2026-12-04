import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.llm.keyword.LlmKeywords as LLM
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testng.keyword.TestNGBuiltinKeywords as TestNGKW
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Keys as Keys

// 1. Buka browser & login
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(GlobalVariable.baseUrl)

WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_nameandima.co.id (1)'), 15)
WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id (1)'), GlobalVariable.email)
WebUI.setEncryptedText(findTestObject('Page_Create Next App/input__1'), GlobalVariable.passwordEnc)
WebUI.sendKeys(findTestObject('Page_Create Next App/input__1'), Keys.chord(Keys.ENTER))

// 2. Buka menu Biaya Pelanggan
WebUI.waitForElementClickable(findTestObject('Page_Create Next App/a_Biaya Pelanggan'), 15)
WebUI.click(findTestObject('Page_Create Next App/a_Biaya Pelanggan'))

// 3. Pilih periode November 2026
TestObject dropdownPeriode = findTestObject('Page_Create Next App/select_PeriodePilih periodeNovember 2026Septembe')
WebUI.waitForElementVisible(dropdownPeriode, 15)
WebUI.selectOptionByValue(dropdownPeriode, GlobalVariable.periode, false)
WebUI.delay(2)

// 4. Pilih perusahaan PT CEVA, lalu cek angkanya
TestObject kolomCari = findTestObject('Page_Create Next App/input_Cari (1)')
WebUI.click(kolomCari)
TestObject btnPerusahaan1 = andima.Helper.companyButton(GlobalVariable.perusahaan1)
WebUI.waitForElementClickable(btnPerusahaan1, GlobalVariable.timeout)
WebUI.click(btnPerusahaan1)
WebUI.delay(2)
WebUI.verifyTextPresent(GlobalVariable.perusahaan1, false)
WebUI.verifyTextPresent(andima.Helper.expectedRupiah(GlobalVariable.perusahaan1, GlobalVariable.periode), false)

// 5. HAPUS dulu isi kolom pencarian (kalau tidak, teks baru menempel di teks lama)
WebUI.click(kolomCari)
WebUI.sendKeys(kolomCari, Keys.chord(Keys.CONTROL, 'a'))
WebUI.sendKeys(kolomCari, Keys.chord(Keys.BACK_SPACE))
WebUI.setText(kolomCari, GlobalVariable.perusahaan2)

// 6. Pilih PT DBG LOGISTIC INDONESIA (dicari berdasarkan teks)
TestObject namaDbg = andima.Helper.spanByText(GlobalVariable.perusahaan2)
WebUI.waitForElementClickable(namaDbg, 15)
WebUI.click(namaDbg)
WebUI.delay(2)
WebUI.verifyTextPresent(andima.Helper.expectedRupiah(GlobalVariable.perusahaan2, GlobalVariable.periode), false)

// 7. Buka rincian lalu tutup
WebUI.waitForElementClickable(findTestObject('Page_Create Next App/button_Lihat rincian PT DBG LOGISTIC INDONESIA'), 15)
WebUI.click(findTestObject('Page_Create Next App/button_Lihat rincian PT DBG LOGISTIC INDONESIA'))
WebUI.waitForElementClickable(findTestObject('Page_Create Next App/svg_lucide lucide-x'), 15)
WebUI.click(findTestObject('Page_Create Next App/svg_lucide lucide-x'))

// 8. Tutup browser
WebUI.closeBrowser()

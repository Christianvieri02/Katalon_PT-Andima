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

// ===== GANTI PATH INI sesuai lokasi file CSV di laptopmu =====
String csvPath = andima.Helper.csvPath()

// 1. Buka browser & website
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(GlobalVariable.baseUrl)

// 2. Login
WebUI.waitForElementVisible(findTestObject('Page_Create Next App/button_LOGIN'), 15)
WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id'), GlobalVariable.email)
WebUI.setEncryptedText(findTestObject('Page_Create Next App/input_'), GlobalVariable.passwordEnc)
WebUI.click(findTestObject('Page_Create Next App/button_LOGIN'))

// 3. Cari perusahaan
WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_Cari'), 15)
WebUI.setText(findTestObject('Page_Create Next App/input_Cari'), GlobalVariable.perusahaanUnggah)
WebUI.sendKeys(findTestObject('Page_Create Next App/input_Cari'), Keys.chord(Keys.ENTER))

// 4. Buka halaman Unggah Laporan Penjualan
WebUI.waitForElementClickable(findTestObject('Page_Create Next App/a_Unggah Laporan Penjualan'), 15)
WebUI.click(findTestObject('Page_Create Next App/a_Unggah Laporan Penjualan'))

// 5. Isi Kalender laporan = November 2026
// Kolom bertipe "month" diisi lewat JavaScript (format yyyy-MM), lalu picu event agar aplikasi membacanya
WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_Kalender laporan'), 15)
def kolomBulan = WebUI.findWebElement(findTestObject('Page_Create Next App/input_Kalender laporan'), 15)
WebUI.executeJavaScript("var el = arguments[0]; var setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set; setter.call(el, arguments[1]); el.dispatchEvent(new Event('input', {bubbles: true})); el.dispatchEvent(new Event('change', {bubbles: true}));", Arrays.asList(kolomBulan, GlobalVariable.periodeBulan))
WebUI.delay(3)
WebUI.uploadFile(findTestObject('Page_Create Next App/input_sales-report-file'), csvPath)

// 6. Konfirmasi & simpan
WebUI.waitForElementClickable(findTestObject('Page_Create Next App/button_Konfirmasi Penyimpanan'), 15)
WebUI.click(findTestObject('Page_Create Next App/button_Konfirmasi Penyimpanan'))
WebUI.waitForElementClickable(findTestObject('Page_Create Next App/button_Simpan data'), 15)
WebUI.click(findTestObject('Page_Create Next App/button_Simpan data'))

// 7. Verifikasi: badge status "Menunggu" harus muncul di tabel Riwayat Unggahan (maks 30 detik)
// Badge ini hanya ada setelah data benar-benar tersimpan
TestObject statusRiwayat = new TestObject('statusRiwayat')
statusRiwayat.addProperty('xpath', com.kms.katalon.core.testobject.ConditionType.EQUALS, "//td[normalize-space(.)='Menunggu'] | //span[normalize-space(.)='Menunggu']")
WebUI.waitForElementPresent(statusRiwayat, 30)
WebUI.verifyElementPresent(statusRiwayat, 5)

// 8. Tutup browser
WebUI.closeBrowser()

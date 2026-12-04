import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testobject.ConditionType as ConditionType
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Keys as Keys

// 1. Buka browser & login
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(GlobalVariable.baseUrl)

WebUI.waitForElementVisible(findTestObject('Page_Create Next App/button_LOGIN'), GlobalVariable.timeout)
WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id'), GlobalVariable.email)
WebUI.setEncryptedText(findTestObject('Page_Create Next App/input_'), GlobalVariable.passwordEnc)
WebUI.click(findTestObject('Page_Create Next App/button_LOGIN'))

// 2. Cari perusahaan
WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_Cari'), GlobalVariable.timeout)
WebUI.setText(findTestObject('Page_Create Next App/input_Cari'), GlobalVariable.perusahaanUnggah)
WebUI.sendKeys(findTestObject('Page_Create Next App/input_Cari'), Keys.chord(Keys.ENTER))

// 3. Buka halaman Unggah Laporan Penjualan (klik link yang terlihat)
WebUI.waitForElementPresent(findTestObject('Page_Create Next App/a_Unggah Laporan Penjualan'), GlobalVariable.timeout)
WebUI.delay(2)
WebUI.executeJavaScript("var els = document.querySelectorAll(\"a[href='/data-upload']\"); for (var i=0; i<els.length; i++) { if (els[i].offsetParent !== null) { els[i].click(); break; } }", null)

// 4. Negative: Isi periode bulan TANPA mengunggah file CSV
WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_Kalender laporan'), GlobalVariable.timeout)
def kolomBulan = WebUI.findWebElement(findTestObject('Page_Create Next App/input_Kalender laporan'), GlobalVariable.timeout)
WebUI.executeJavaScript("var el = arguments[0]; var setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set; setter.call(el, arguments[1]); el.dispatchEvent(new Event('input', {bubbles: true})); el.dispatchEvent(new Event('change', {bubbles: true}));", Arrays.asList(kolomBulan, GlobalVariable.periodeBulan))
WebUI.delay(2)

// 5. Verifikasi: Tombol Simpan data tidak muncul karena belum ada file yang diunggah
WebUI.verifyElementNotPresent(findTestObject('Page_Create Next App/button_Simpan data'), 5)

// 6. Tutup browser
WebUI.closeBrowser()

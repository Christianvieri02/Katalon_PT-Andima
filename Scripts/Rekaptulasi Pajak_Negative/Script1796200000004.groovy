import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable

// 1. Buka browser & login
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(GlobalVariable.baseUrl)

WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_nameandima.co.id (2)'), GlobalVariable.timeout)
WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id (2)'), GlobalVariable.email)
WebUI.setEncryptedText(findTestObject('Page_Create Next App/input_ (2)'), GlobalVariable.passwordEnc)
WebUI.click(findTestObject('Page_Create Next App/button_LOGIN (1)'))

// 2. Buka menu Rekapitulasi Pajak & terapkan filter (klik link yang terlihat)
WebUI.waitForElementPresent(findTestObject('Page_Create Next App/span_Rekapitulasi Pajak'), GlobalVariable.timeout)
WebUI.delay(2)
WebUI.executeJavaScript("var els = document.querySelectorAll(\"a[href='/tax-tracing']\"); for (var i=0; i<els.length; i++) { if (els[i].offsetParent !== null) { els[i].click(); break; } }", null)
WebUI.waitForElementClickable(findTestObject('Page_Create Next App/button_Terapkan Filter'), GlobalVariable.timeout)
WebUI.click(findTestObject('Page_Create Next App/button_Terapkan Filter'))

// 3. Negative: Cari perusahaan fiktif di kolom Cari
String perusahaanFiktif = 'TIDAK_ADA_' + GlobalVariable.perusahaan1
TestObject kolomCari = findTestObject('Page_Create Next App/input_Cari (2)')
WebUI.waitForElementClickable(kolomCari, GlobalVariable.timeout)
WebUI.click(kolomCari)
WebUI.setText(kolomCari, perusahaanFiktif)
WebUI.delay(1)

// 4. Verifikasi: Tombol perusahaan tidak muncul
WebUI.verifyElementNotPresent(andima.Helper.companyButton(perusahaanFiktif), 5)
WebUI.verifyElementNotPresent(andima.Helper.companyButton(GlobalVariable.perusahaan1), 5)

// 5. Tutup browser
WebUI.closeBrowser()

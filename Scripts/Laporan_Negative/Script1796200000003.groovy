import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable

// 1. Buka browser & login
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(GlobalVariable.baseUrl)

WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_nameandima.co.id (5)'), GlobalVariable.timeout)
WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id (5)'), GlobalVariable.email)
WebUI.setEncryptedText(findTestObject('Page_Create Next App/input_ (5)'), GlobalVariable.passwordEnc)
WebUI.click(findTestObject('Page_Create Next App/button_LOGIN (4)'))

// 2. Masuk ke menu Laporan (klik link yang terlihat agar tidak terkena elemen sidebar tersembunyi)
WebUI.waitForElementPresent(findTestObject('Page_Create Next App/a_Laporan'), GlobalVariable.timeout)
WebUI.delay(2)
WebUI.executeJavaScript("var els = document.querySelectorAll(\"a[href='/export-report']\"); for (var i=0; i<els.length; i++) { if (els[i].offsetParent !== null) { els[i].click(); break; } }", null)

// 3. Negative: Cari perusahaan yang tidak ada di daftar
String perusahaanFiktif = 'TIDAK_ADA_' + GlobalVariable.perusahaan1
TestObject kolomCari = findTestObject('Page_Create Next App/input_Cari (3)')
WebUI.waitForElementClickable(kolomCari, GlobalVariable.timeout)
WebUI.click(kolomCari)
WebUI.setText(kolomCari, perusahaanFiktif)
WebUI.delay(1)

// 4. Verifikasi: Tombol perusahaan tidak muncul & tidak ada data perusahaan1
WebUI.verifyElementNotPresent(andima.Helper.companyButton(perusahaanFiktif), 5)
WebUI.verifyElementNotPresent(andima.Helper.companyButton(GlobalVariable.perusahaan1), 5)

// 5. Keluar & tutup browser
WebUI.executeJavaScript("var els = document.querySelectorAll(\"button[aria-label='Keluar']\"); for (var i=0; i<els.length; i++) { if (els[i].offsetParent !== null) { els[i].click(); break; } }", null)
WebUI.closeBrowser()

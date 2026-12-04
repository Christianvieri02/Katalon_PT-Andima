import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Keys as Keys

// 1. Buka browser & login
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(GlobalVariable.baseUrl)

WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_nameandima.co.id (1)'), GlobalVariable.timeout)
WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id (1)'), GlobalVariable.email)
WebUI.setEncryptedText(findTestObject('Page_Create Next App/input__1'), GlobalVariable.passwordEnc)
WebUI.sendKeys(findTestObject('Page_Create Next App/input__1'), Keys.chord(Keys.ENTER))

// 2. Buka menu Biaya Pelanggan (klik link yang terlihat agar tidak terkena elemen sidebar tersembunyi)
WebUI.waitForElementPresent(findTestObject('Page_Create Next App/a_Biaya Pelanggan'), GlobalVariable.timeout)
WebUI.delay(2)
WebUI.executeJavaScript("var els = document.querySelectorAll(\"a[href='/customer-cost']\"); for (var i=0; i<els.length; i++) { if (els[i].offsetParent !== null) { els[i].click(); break; } }", null)

// 3. Pilih periode
TestObject dropdownPeriode = findTestObject('Page_Create Next App/select_PeriodePilih periodeNovember 2026Septembe')
WebUI.waitForElementVisible(dropdownPeriode, GlobalVariable.timeout)
WebUI.selectOptionByValue(dropdownPeriode, GlobalVariable.periode, false)
WebUI.delay(2)

// 4. Negative: Cari perusahaan yang tidak terdaftar di sistem
String perusahaanFiktif = 'TIDAK_ADA_' + GlobalVariable.perusahaan1
TestObject kolomCari = findTestObject('Page_Create Next App/input_Cari (1)')
WebUI.waitForElementClickable(kolomCari, GlobalVariable.timeout)
WebUI.click(kolomCari)
WebUI.setText(kolomCari, perusahaanFiktif)
WebUI.delay(1)

// 5. Verifikasi: Tombol perusahaan fiktif & data perusahaan1 tidak muncul
WebUI.verifyElementNotPresent(andima.Helper.companyButton(perusahaanFiktif), 5)
WebUI.verifyElementNotPresent(andima.Helper.companyButton(GlobalVariable.perusahaan1), 5)

// 6. Tutup browser
WebUI.closeBrowser()

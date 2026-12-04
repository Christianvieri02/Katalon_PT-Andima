import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable

// 1. Buka browser & aplikasi
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(GlobalVariable.baseUrl)

// 2. Negative: Login dengan email yang salah
String emailSalah = 'salah.' + GlobalVariable.email
WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_nameandima.co.id (4)'), GlobalVariable.timeout)
WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id (4)'), emailSalah)
WebUI.setEncryptedText(findTestObject('Page_Create Next App/input_ (4)'), GlobalVariable.passwordEnc)
WebUI.click(findTestObject('Page_Create Next App/button_LOGIN (3)'))
WebUI.delay(2)

// 3. Verifikasi: Tetap tertahan di halaman login & menu Validasi tidak bisa diakses
WebUI.verifyElementPresent(findTestObject('Page_Create Next App/button_LOGIN (3)'), 5)
WebUI.verifyElementNotPresent(findTestObject('Page_Create Next App/a_Validasi'), 5)

// 4. Screenshot hasil & tutup browser
WebUI.takeScreenshot()
WebUI.closeBrowser()

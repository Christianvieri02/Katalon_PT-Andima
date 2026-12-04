
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.testobject.TestObject
import internal.GlobalVariable as GlobalVariable

// 1. Membuka browser
WebUI.openBrowser('')

// 2. Membuka aplikasi
WebUI.navigateToUrl(GlobalVariable.baseUrl)

// 3. Login
WebUI.waitForElementVisible(
	findTestObject('Page_Create Next App/input_nameandima.co.id (4)'), 15
)

WebUI.setText(
	findTestObject('Page_Create Next App/input_nameandima.co.id (4)'),
	GlobalVariable.email
)

WebUI.setEncryptedText(
	findTestObject('Page_Create Next App/input_ (4)'),
	GlobalVariable.passwordEnc
)

WebUI.click(
	findTestObject('Page_Create Next App/button_LOGIN (3)')
)

// 4. Masuk ke menu Validasi
WebUI.waitForElementClickable(
	findTestObject('Page_Create Next App/a_Validasi'), 15
)

WebUI.click(
	findTestObject('Page_Create Next App/a_Validasi')
)

// 5. Menunggu tombol Buka Laporan
TestObject tombolBukaLaporan = findTestObject(
	'Page_Create Next App/a_Buka Laporan'
)

WebUI.waitForElementClickable(tombolBukaLaporan, 15)

// 6. Klik Buka Laporan
WebUI.click(tombolBukaLaporan)

WebUI.comment('Laporan sudah tervalidasi dan berhasil dibuka')

// 7. Screenshot hasil
WebUI.takeScreenshot()

// 8. Menutup browser
WebUI.closeBrowser()

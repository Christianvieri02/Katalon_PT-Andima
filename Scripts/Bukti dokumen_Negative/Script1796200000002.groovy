import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable

// 1. Buka browser & langsung akses halaman Bukti Dokumen tanpa login
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(GlobalVariable.baseUrl + 'evidence')
WebUI.delay(2)

// 2. Verifikasi: Ikon/konten Bukti Dokumen tidak tampil ketika diakses tanpa login
WebUI.verifyElementNotPresent(findTestObject('Page_Create Next App/svg_lucide lucide-eye (1)'), 5)

// 3. Tutup browser
WebUI.closeBrowser()

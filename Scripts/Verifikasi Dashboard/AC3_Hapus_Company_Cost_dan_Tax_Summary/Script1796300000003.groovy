import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.util.KeywordUtil as KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable

// 1. Buka browser & login
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(GlobalVariable.baseUrl)

WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_nameandima.co.id'), GlobalVariable.timeout)
WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id'), GlobalVariable.email)
WebUI.setEncryptedText(findTestObject('Page_Create Next App/input_'), GlobalVariable.passwordEnc)
WebUI.click(findTestObject('Page_Create Next App/button_LOGIN'))

WebUI.waitForElementPresent(findTestObject('Page_Create Next App/a_Laporan'), GlobalVariable.timeout)
WebUI.delay(4)

// 2. Pastikan Company Cost & Tax Summary sudah dihapus dari Dashboard dan layout tidak berantakan
def res = WebUI.executeJavaScript("""
	var main = document.querySelector('main') || document.body;
	var text = (main.innerText || '').toLowerCase();
	var hasCompanyCost = text.indexOf('company cost') !== -1;
	var hasTaxSummary = text.indexOf('tax summary') !== -1;
	var overflowX = document.documentElement.scrollWidth > window.innerWidth + 2;
	return {
		hasCompanyCost: hasCompanyCost,
		hasTaxSummary: hasTaxSummary,
		overflowX: overflowX
	};
""", null) as Map

WebUI.takeScreenshot()
WebUI.comment("Cek penghapusan Company Cost & Tax Summary: ${res}")

if (res.hasCompanyCost || res.hasTaxSummary) {
	KeywordUtil.markFailed("Bagian lama masih muncul -> Company Cost: ${res.hasCompanyCost}, Tax Summary: ${res.hasTaxSummary}")
}
if (res.overflowX) {
	KeywordUtil.markFailed('Layout Dashboard melebar melebihi viewport (overflow horizontal).')
}

WebUI.closeBrowser()

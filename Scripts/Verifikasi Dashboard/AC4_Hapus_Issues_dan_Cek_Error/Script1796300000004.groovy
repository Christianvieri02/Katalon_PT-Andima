import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.util.KeywordUtil as KeywordUtil
import com.kms.katalon.core.webui.driver.DriverFactory as DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.logging.LogType as LogType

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

// 2. Pastikan bagian Issues sudah tidak tampil di halaman
Boolean hasIssues = WebUI.executeJavaScript("""
	var main = document.querySelector('main') || document.body;
	var headings = Array.from(main.querySelectorAll('h1, h2, h3, h4, span, div')).filter(function(el) {
		if (el.offsetParent === null) return false;
		var t = (el.innerText || '').trim().toLowerCase();
		return t === 'issues' || t === 'issue';
	});
	return headings.length > 0;
""", null) as Boolean

// 3. Cek log error pada browser console
def logs = DriverFactory.getWebDriver().manage().logs().get(LogType.BROWSER).getAll()
List<String> severeErrors = logs.findAll { it.level.getName() == 'SEVERE' }.collect { it.message }

WebUI.takeScreenshot()
WebUI.comment("Bagian Issues tampil: ${hasIssues} | Browser SEVERE errors: ${severeErrors}")

if (hasIssues) {
	KeywordUtil.markFailed('Bagian "Issues" masih tampil di halaman Dashboard.')
}
if (!severeErrors.isEmpty()) {
	KeywordUtil.markFailed('Ditemukan error di browser console / network: ' + severeErrors)
}

WebUI.closeBrowser()

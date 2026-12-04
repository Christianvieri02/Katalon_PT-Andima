import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.util.KeywordUtil as KeywordUtil
import com.kms.katalon.core.webui.driver.DriverFactory as DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Dimension as Dimension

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

// 2. Uji di berbagai resolusi layar (Maximize/Desktop, Laptop 1280x720, Tablet 768x768)
def driver = DriverFactory.getWebDriver()
List<List<Integer>> resolutions = [[0, 0], [1280, 720], [768, 768]]

for (List<Integer> resSize : resolutions) {
	if (resSize[0] == 0) {
		WebUI.maximizeWindow()
	} else {
		driver.manage().window().setSize(new Dimension(resSize[0], resSize[1]))
	}
	WebUI.delay(3)
	String labelRes = (resSize[0] == 0) ? 'Maximize' : "${resSize[0]}x${resSize[1]}"

	def check = WebUI.executeJavaScript("""
		var main = document.querySelector('main') || document.body;
		var hasTotalCompanies = (main.innerText || '').toLowerCase().indexOf('total companies') !== -1;
		var overflowX = document.documentElement.scrollWidth > window.innerWidth + 2;
		return { hasTotalCompanies: hasTotalCompanies, overflowX: overflowX };
	""", null) as Map

	WebUI.takeScreenshot()
	WebUI.comment("Resolusi ${labelRes} -> ${check}")

	if (check.hasTotalCompanies) {
		KeywordUtil.markFailed("Kartu 'Total Companies' masih muncul di resolusi ${labelRes}.")
	}
	if (check.overflowX) {
		KeywordUtil.markFailed("Layout kartu tidak proporsional / overflow di resolusi ${labelRes}.")
	}
}

WebUI.closeBrowser()

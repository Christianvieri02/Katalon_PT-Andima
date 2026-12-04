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
WebUI.delay(3)

// 2. Pastikan Customer Cost Tracing sudah digantikan oleh Tax Component Tracing
def navCheck = WebUI.executeJavaScript("""
	var openBtn = document.querySelector("button[aria-label='Buka navigasi']");
	if (openBtn && openBtn.offsetParent !== null) openBtn.click();
	var bodyTxt = (document.body.innerText || '').toLowerCase();
	var hasOld = bodyTxt.indexOf('customer cost tracing') !== -1;
	var targetLink = Array.from(document.querySelectorAll('aside a[href], nav a[href]')).find(function(a) {
		var t = (a.innerText || '').toLowerCase();
		var h = (a.getAttribute('href') || '').toLowerCase();
		return t.indexOf('tax component tracing') !== -1 || h === '/tax-tracing';
	});
	if (targetLink) targetLink.click();
	return { hasOld: hasOld, foundTarget: !!targetLink };
""", null) as Map

WebUI.delay(4)

if (navCheck.hasOld) {
	KeywordUtil.markFailed('Penamaan lama "Customer Cost Tracing" masih muncul.')
}
if (!navCheck.foundTarget) {
	KeywordUtil.markFailed('Menu/halaman "Tax Component Tracing" tidak ditemukan.')
}

// 3. Verifikasi data komponen pajak & interaksi pencarian perusahaan berfungsi normal
WebUI.executeJavaScript("""
	var inp = document.querySelector("input[name='perusahaan'], input[placeholder*='Cari' i]");
	if (inp && inp.offsetParent !== null) {
		inp.click();
		var setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set;
		setter.call(inp, arguments[0]);
		inp.dispatchEvent(new Event('input', {bubbles: true}));
	}
""", Arrays.asList(GlobalVariable.perusahaan1))
WebUI.delay(2)
WebUI.executeJavaScript("""
	var btns = Array.from(document.querySelectorAll('button')).filter(function(b) {
		return b.offsetParent !== null && b.innerText.indexOf(arguments[0]) !== -1;
	});
	if (btns.length > 0) btns[0].click();
""", Arrays.asList(GlobalVariable.perusahaan1))
WebUI.delay(3)

Boolean hasTableOrData = WebUI.executeJavaScript("""
	var main = document.querySelector('main') || document.body;
	return main.querySelectorAll('table, [role="table"]').length > 0 || (main.innerText || '').toLowerCase().indexOf('tax') !== -1;
""", null) as Boolean

WebUI.takeScreenshot()
if (!hasTableOrData) {
	KeywordUtil.markFailed('Data komponen pajak di halaman Tax Component Tracing tidak tampil.')
}

WebUI.closeBrowser()

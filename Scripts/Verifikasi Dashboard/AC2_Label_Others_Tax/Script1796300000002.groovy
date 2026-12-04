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

// 2. Verifikasi seluruh label Others Cost sudah menjadi Others Tax (cek juga padanan ID 'Pajak Lainnya' atau tombol bahasa EN)
def res = WebUI.executeJavaScript("""
	var main = document.querySelector('main') || document.body;
	var text = (main.innerText || '').toLowerCase();
	var hasOthersTax = text.indexOf('others tax') !== -1 || text.indexOf('pajak lainnya') !== -1;
	var hasOthersCost = text.indexOf('others cost') !== -1 || text.indexOf('biaya lainnya') !== -1;
	if (!hasOthersTax) {
		var enBtn = Array.from(document.querySelectorAll('button')).find(function(b){ return b.offsetParent !== null && (b.innerText||'').trim() === 'EN'; });
		if (enBtn) { enBtn.click(); }
	}
	return {
		hasOthersTax: hasOthersTax,
		hasOthersCost: hasOthersCost,
		clickedEn: (!hasOthersTax)
	};
""", null) as Map

if (res.clickedEn) {
	WebUI.delay(2)
	res = WebUI.executeJavaScript("""
		var main = document.querySelector('main') || document.body;
		var text = (main.innerText || '').toLowerCase();
		return {
			hasOthersTax: text.indexOf('others tax') !== -1,
			hasOthersCost: text.indexOf('others cost') !== -1,
			sample: (main.innerText || '').replace(/\\s+/g, ' ').slice(0, 350)
		};
	""", null) as Map
}

WebUI.takeScreenshot()
WebUI.comment("Cek label Others Tax: ${res}")

if (res.hasOthersCost) {
	KeywordUtil.markFailed('Masih ditemukan penamaan lama "Others Cost" di Dashboard.')
}
if (!res.hasOthersTax) {
	KeywordUtil.markFailed('Label baru "Others Tax" tidak ditemukan di Dashboard. Teks Dashboard: ' + (res.sample ?: ''))
}

WebUI.closeBrowser()

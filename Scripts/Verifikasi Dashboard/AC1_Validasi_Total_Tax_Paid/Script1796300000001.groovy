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

// 2. Pastikan Total Monthly Cost sudah berganti menjadi Total Tax Paid
def res = WebUI.executeJavaScript("""
	var main = document.querySelector('main') || document.body;
	var fullText = (main.innerText || '').toLowerCase();
	var hasOld = fullText.indexOf('total monthly cost') !== -1;
	var hasNew = fullText.indexOf('total tax paid') !== -1;

	function parseRp(str) {
		var m = str.match(/Rp\\s*([\\d.,]+)/i);
		if (!m) return null;
		var clean = m[1].replace(/\\./g, '').replace(/,/g, '.');
		return parseFloat(clean);
	}

	function findMetricValue(labels) {
		var cards = Array.from(main.querySelectorAll('div, section')).filter(function(el) {
			if (el.offsetParent === null) return false;
			var t = (el.innerText || '').toLowerCase();
			return labels.some(function(lb) { return t.indexOf(lb) !== -1; }) && t.indexOf('rp') !== -1;
		});
		if (cards.length === 0) return null;
		// Ambil elemen terdalam/terkecil yang memuat label dan nilai Rp
		cards.sort(function(a, b) { return a.innerText.length - b.innerText.length; });
		return parseRp(cards[0].innerText);
	}

	var totalTaxPaid = findMetricValue(['total tax paid']);
	var vat11 = findMetricValue(['vat 11%']);
	var vat11p = findMetricValue(['vat 1,1%', 'vat 1.1%']);
	var wht = findMetricValue(['wht']);
	var others = findMetricValue(['others tax', 'others']);

	return {
		hasOld: hasOld,
		hasNew: hasNew,
		totalTaxPaid: totalTaxPaid,
		vat11: vat11,
		vat11p: vat11p,
		wht: wht,
		others: others
	};
""", null) as Map

WebUI.comment("Hasil cek Total Tax Paid: ${res}")
WebUI.takeScreenshot()

if (res.hasOld) {
	KeywordUtil.markFailed('Label lama "Total Monthly Cost" masih muncul di Dashboard.')
}
if (!res.hasNew || res.totalTaxPaid == null) {
	KeywordUtil.markFailed('Kartu "Total Tax Paid" tidak ditemukan di Dashboard.')
}
if (res.vat11 != null && res.vat11p != null && res.wht != null && res.others != null) {
	BigDecimal sum = (res.vat11 as BigDecimal) + (res.vat11p as BigDecimal) + (res.wht as BigDecimal) + (res.others as BigDecimal)
	BigDecimal actual = res.totalTaxPaid as BigDecimal
	if ((sum - actual).abs() > 1) {
		KeywordUtil.markFailed("Total Tax Paid (${actual}) tidak sama dengan penjumlahan manual (${sum}).")
	}
}

WebUI.closeBrowser()

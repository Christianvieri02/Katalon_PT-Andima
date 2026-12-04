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

// 2. Ambil semua href menu sidebar yang terlihat
List<String> menuHrefs = WebUI.executeJavaScript("""
	var links = Array.from(document.querySelectorAll('aside a[href], nav a[href]'))
		.filter(function(el) { return el.offsetParent !== null; });
	var seen = [];
	links.forEach(function(el) {
		var h = el.getAttribute('href');
		if (h && seen.indexOf(h) === -1) seen.push(h);
	});
	return seen;
""", null) as List<String>

// 3. Cek judul halaman & ringkasan singkat di setiap halaman tidak bertumpuk
for (String href : menuHrefs) {
	WebUI.executeJavaScript("""
		var links = document.querySelectorAll('aside a[href="' + arguments[0] + '"], nav a[href="' + arguments[0] + '"]');
		for (var i = 0; i < links.length; i++) {
			if (links[i].offsetParent !== null) { links[i].click(); break; }
		}
	""", Arrays.asList(href))
	// Tunggu URL berubah & halaman selesai render
	for (int t = 0; t < 10; t++) {
		String curPath = WebUI.executeJavaScript("return window.location.pathname;", null) as String
		if (curPath == href) break
		WebUI.delay(1)
	}
	WebUI.delay(4)

	def check = WebUI.executeJavaScript("""
		var container = document.querySelector('main') || document.body;
		var headings = Array.from(container.querySelectorAll('h1, h2')).filter(function(el) {
			return el.offsetParent !== null && el.innerText.trim().length > 0;
		});
		if (headings.length === 0) return { ok: false, reason: 'Judul halaman (h1/h2) tidak ditemukan.' };
		var h = headings[0];
		var hRect = h.getBoundingClientRect();

		var paras = Array.from(container.querySelectorAll('p')).filter(function(el) {
			if (el.offsetParent === null || el.innerText.trim().length === 0) return false;
			var r = el.getBoundingClientRect();
			return r.top >= hRect.top && r.top <= hRect.bottom + 120;
		});
		if (paras.length === 0) return { ok: false, reason: 'Ringkasan singkat di bawah judul tidak ditemukan.' };
		var p = paras[0];
		var pRect = p.getBoundingClientRect();

		var overlap = (hRect.bottom > pRect.top + 2);
		var overflowX = (hRect.right > window.innerWidth + 2 || pRect.right > window.innerWidth + 2);
		if (overlap) return { ok: false, reason: 'Judul dan ringkasan saling bertumpuk.' };
		if (overflowX) return { ok: false, reason: 'Tampilan judul/ringkasan keluar batas layar.' };
		return { ok: true, title: h.innerText.trim(), summary: p.innerText.trim() };
	""", null) as Map

	WebUI.comment("Halaman ${href}: ${check}")
	if (!check.ok) {
		KeywordUtil.markFailed("Halaman '${href}' gagal verifikasi judul/ringkasan: ${check.reason}")
	}
	WebUI.delay(2)
}

WebUI.delay(3)
WebUI.closeBrowser()

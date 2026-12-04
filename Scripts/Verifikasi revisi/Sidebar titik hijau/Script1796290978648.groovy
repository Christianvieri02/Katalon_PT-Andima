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

// Pastikan sidebar terbuka jika tombol Buka navigasi terlihat
WebUI.executeJavaScript("""
	var openBtn = document.querySelector("button[aria-label='Buka navigasi']");
	if (openBtn && openBtn.offsetParent !== null) openBtn.click();
""", null)
WebUI.delay(1)

// 2. Ambil semua href menu sidebar (abaikan link detail berparameter '?')
List<String> menuHrefs = WebUI.executeJavaScript("""
	var links = Array.from(document.querySelectorAll('aside a[href], nav a[href]'));
	var seen = [];
	links.forEach(function(el) {
		var h = el.getAttribute('href');
		if (h && h.charAt(0) === '/' && h !== '/' && h.indexOf('?') === -1 && seen.indexOf(h) === -1) seen.push(h);
	});
	return seen;
""", null) as List<String>

WebUI.comment('Jumlah menu sidebar ditemukan: ' + menuHrefs.size() + ' -> ' + menuHrefs)

// 3. Kunjungi setiap menu dan pastikan tanda titik hijau hanya muncul pada menu yang sedang dibuka
for (String href : menuHrefs) {
	WebUI.executeJavaScript("""
		var openBtn = document.querySelector("button[aria-label='Buka navigasi']");
		if (openBtn && openBtn.offsetParent !== null) openBtn.click();
	""", null)
	WebUI.delay(1)
	WebUI.executeJavaScript("""
		var links = document.querySelectorAll('a[href="' + arguments[0] + '"]');
		for (var i = 0; i < links.length; i++) {
			if (links[i].offsetParent !== null) { links[i].click(); break; }
		}
	""", Arrays.asList(href))
	for (int t = 0; t < 10; t++) {
		String curPath = WebUI.executeJavaScript("return window.location.pathname;", null) as String
		if (curPath == href) break
		WebUI.delay(1)
	}
	WebUI.delay(4)

	def hasil = WebUI.executeJavaScript("""
		function isGreenColor(col) {
			if (!col || col === 'rgba(0, 0, 0, 0)' || col === 'transparent') return false;
			var mRgb = col.match(/rgba?\\((\\d+),\\s*(\\d+),\\s*(\\d+)/);
			if (mRgb) {
				var r = parseInt(mRgb[1]), g = parseInt(mRgb[2]), b = parseInt(mRgb[3]);
				return g > r + 20 && g > b;
			}
			var mOk = col.match(/oklch\\(\\s*([\\d.]+)\\s+([\\d.]+)\\s+([\\d.]+)/);
			if (mOk) {
				var c = parseFloat(mOk[2]), h = parseFloat(mOk[3]);
				return c >= 0.08 && h >= 115 && h <= 185;
			}
			return false;
		}
		var activePath = window.location.pathname;
		var links = Array.from(document.querySelectorAll('aside a[href], nav a[href]'))
			.filter(function(el) { return el.offsetParent !== null && (el.getAttribute('href') || '').indexOf('?') === -1; });
		var dotMenus = [];
		links.forEach(function(a) {
			var hasDot = false;
			if (a.textContent.indexOf('•') !== -1) hasDot = true;
			var elems = [a].concat(Array.from(a.querySelectorAll('span, div, i, svg, circle')));
			for (var i = 0; i < elems.length; i++) {
				var c = elems[i];
				var cls = (c.getAttribute('class') || '').toLowerCase();
				var st = window.getComputedStyle(c);
				var stBefore = window.getComputedStyle(c, '::before');
				var stAfter = window.getComputedStyle(c, '::after');
				var isGreenClass = cls.indexOf('emerald') !== -1 || cls.indexOf('green') !== -1 || cls.indexOf('teal') !== -1;
				if (isGreenClass || isGreenColor(st.backgroundColor) || isGreenColor(st.color) || isGreenColor(st.fill) ||
					isGreenColor(stBefore.backgroundColor) || isGreenColor(stAfter.backgroundColor)) {
					if (c !== a || stBefore.backgroundColor !== 'rgba(0, 0, 0, 0)' || stAfter.backgroundColor !== 'rgba(0, 0, 0, 0)') {
						hasDot = true;
						break;
					}
				}
			}
			if (hasDot && dotMenus.indexOf(a.getAttribute('href')) === -1) dotMenus.push(a.getAttribute('href'));
		});
		return { path: activePath, dots: dotMenus };
	""", null) as Map

	List dots = hasil.dots as List
	WebUI.comment("Halaman ${hasil.path} -> titik hijau pada: ${dots}")
	if (dots.size() != 1 || dots[0] != href) {
		KeywordUtil.markFailed("Di halaman '${href}', titik hijau ditemukan pada ${dots} (seharusnya hanya pada ['${href}'])")
	}
	WebUI.delay(3)
}

WebUI.delay(3)
WebUI.closeBrowser()

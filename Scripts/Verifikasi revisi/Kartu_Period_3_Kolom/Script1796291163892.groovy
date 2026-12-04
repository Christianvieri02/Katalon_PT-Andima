import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.testobject.TestObject as TestObject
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

// Tunggu login selesai & halaman dashboard terbuka (tanpa warning timeout)
for (int w = 0; w < GlobalVariable.timeout; w++) {
	Boolean ready = WebUI.executeJavaScript("return window.location.pathname !== '/' && document.querySelector('header, aside, nav') !== null;", null) as Boolean
	if (ready) break
	WebUI.delay(1)
}
WebUI.delay(3)

List<String> pages = ['/monthly-closing', '/export-report']

for (String href : pages) {
	String menuLabel = (href == '/monthly-closing') ? 'Validasi' : 'Laporan'

	// Cari link berdasarkan href atau teks menu; jika belum muncul, coba buka navigasi/dropdown CCR
	def navRes = WebUI.executeJavaScript("""
		function findMenu(targetHref, targetLabel) {
			var links = Array.from(document.querySelectorAll('a'));
			var byHref = links.filter(function(a) { return (a.getAttribute('href') || '') === targetHref; });
			if (byHref.length > 0) return byHref[0];
			var byText = links.filter(function(a) { return (a.innerText || '').trim().toLowerCase() === targetLabel.toLowerCase(); });
			if (byText.length > 0) return byText[0];
			return null;
		}
		var el = findMenu(arguments[0], arguments[1]);
		if (!el) {
			var openBtn = document.querySelector("button[aria-label='Buka navigasi']");
			if (openBtn) openBtn.click();
			var ccrBtns = Array.from(document.querySelectorAll('button')).filter(function(b) {
				return (b.innerText || '').trim().toLowerCase().indexOf('ccr') !== -1;
			});
			if (ccrBtns.length > 0) ccrBtns[0].click();
			el = findMenu(arguments[0], arguments[1]);
		}
		if (el) {
			el.click();
			return { ok: true, clickedHref: el.getAttribute('href'), clickedText: (el.innerText || '').trim() };
		}
		var allLinks = Array.from(document.querySelectorAll('a')).map(function(a) {
			return (a.innerText || '').trim() + ' -> ' + (a.getAttribute('href') || '');
		});
		return { ok: false, path: window.location.pathname, links: allLinks };
	""", Arrays.asList(href, menuLabel)) as Map

	if (navRes == null || navRes['ok'] != true) {
		KeywordUtil.markFailed("Menu '${menuLabel}' (${href}) tidak ditemukan di ${navRes?.get('path')}. Link yang ada: ${navRes?.get('links')}")
	}

	String expectedHref = (navRes['clickedHref'] ?: href) as String
	for (int t = 0; t < 15; t++) {
		String curPath = WebUI.executeJavaScript("return window.location.pathname;", null) as String
		if (curPath != null && curPath.indexOf(expectedHref) != -1) break
		WebUI.delay(1)
	}
	WebUI.delay(5)

	// Jika ada kolom cari perusahaan, pilih perusahaan1 agar kartu detail periodenya tampil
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
	WebUI.delay(4)

	def hasil = WebUI.executeJavaScript("""
		var main = document.querySelector('main') || document.body;
		var curPath = window.location.pathname;
		if (curPath.indexOf(arguments[0]) === -1) {
			return { ok: false, reason: 'Halaman belum berpindah ke ' + arguments[0] + ' (saat ini masih di: ' + curPath + ').' };
		}
		var targetTitle = (arguments[1] === '/monthly-closing') ? 'status periode' : 'pengesahan periode';
		var headings = Array.from(main.querySelectorAll('h1, h2, h3, h4')).filter(function(el) {
			return el.offsetParent !== null && (el.innerText || '').toLowerCase().indexOf(targetTitle) !== -1;
		});
		if (headings.length === 0) {
			var foundH = Array.from(main.querySelectorAll('h1, h2, h3, h4')).filter(function(el){ return el.offsetParent !== null; }).map(function(el){ return el.innerText.trim(); });
			return { ok: false, reason: 'Judul kartu (' + targetTitle + ') tidak ditemukan di ' + curPath + '. Heading yang ada: ' + foundH.join(' | ') };
		}

		// Naik ke elemen kartu pembungkus terdekat dan cari container 3 kolom sejajar (div/dl/ul/section)
		var card = headings[0].closest('section, article, div[class*="rounded"], div[class*="border"], div[class*="shadow"]') || headings[0].parentElement.parentElement;
		var containers = [card].concat(Array.from(card.querySelectorAll('div, dl, ul, section')));
		for (var j = 0; j < containers.length; j++) {
			var kids = Array.from(containers[j].children).filter(function(c) {
				return c.offsetParent !== null && (c.innerText || '').trim().length > 0;
			});
			if (kids.length === 3) {
				var r1 = kids[0].getBoundingClientRect();
				var r2 = kids[1].getBoundingClientRect();
				var r3 = kids[2].getBoundingClientRect();
				var sameRow = Math.abs(r1.top - r2.top) < 20 && Math.abs(r2.top - r3.top) < 20;
				var leftToRight = (r1.left < r2.left && r2.left < r3.left);
				if (sameRow && leftToRight) {
					return { ok: true, cols: kids.map(function(k){ return k.innerText.trim().replace(/\\s+/g, ' '); }) };
				}
			}
		}
		var cardText = (card.innerText || '').trim().replace(/\\s+/g, ' ').slice(0, 180);
		return { ok: false, reason: 'Kartu "' + headings[0].innerText.trim() + '" ditemukan tetapi detailnya belum tampil dalam 3 kolom sejajar. Isi kartu: ' + cardText };
	""", Arrays.asList(expectedHref, href)) as Map

	WebUI.comment("Halaman ${href} -> ${hasil}")
	if (!hasil.ok) {
		KeywordUtil.markFailed("Halaman '${href}' gagal verifikasi 3 kolom sejajar: ${hasil.reason}")
	}
	WebUI.delay(3)
}

WebUI.delay(3)
WebUI.closeBrowser()

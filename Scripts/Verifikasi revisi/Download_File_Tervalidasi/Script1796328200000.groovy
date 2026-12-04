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

// Tunggu halaman dashboard selesai dimuat
for (int w = 0; w < GlobalVariable.timeout; w++) {
	Boolean ready = WebUI.executeJavaScript("return window.location.pathname !== '/' && document.querySelector('header, aside, nav') !== null;", null) as Boolean
	if (ready) break
	WebUI.delay(1)
}
WebUI.delay(3)

// 2. Buka halaman Laporan (/export-report)
def navRes = WebUI.executeJavaScript("""
	function findMenu() {
		var links = Array.from(document.querySelectorAll('a'));
		var byHref = links.filter(function(a) { return (a.getAttribute('href') || '') === '/export-report'; });
		if (byHref.length > 0) return byHref[0];
		var byText = links.filter(function(a) { return (a.innerText || '').trim().toLowerCase() === 'laporan'; });
		if (byText.length > 0) return byText[0];
		return null;
	}
	var el = findMenu();
	if (!el) {
		var openBtn = document.querySelector("button[aria-label='Buka navigasi']");
		if (openBtn) openBtn.click();
		var ccrBtns = Array.from(document.querySelectorAll('button')).filter(function(b) {
			return (b.innerText || '').trim().toLowerCase().indexOf('ccr') !== -1;
		});
		if (ccrBtns.length > 0) ccrBtns[0].click();
		el = findMenu();
	}
	if (el) { el.click(); return { ok: true }; }
	return { ok: false };
""", null) as Map

if (navRes == null || navRes['ok'] != true) {
	WebUI.closeBrowser()
	KeywordUtil.markFailed('Menu Laporan (/export-report) tidak ditemukan.')
	return
}

for (int t = 0; t < 15; t++) {
	String curPath = WebUI.executeJavaScript("return window.location.pathname;", null) as String
	if (curPath != null && curPath.indexOf('/export-report') != -1) break
	WebUI.delay(1)
}
WebUI.delay(3)

// 3. Cari periode yang sudah tervalidasi / disahkan dan tombol Unduh-nya aktif
List<String> periodeOptions = WebUI.executeJavaScript("""
	var sel = document.querySelector('select');
	if (!sel) return [];
	return Array.from(sel.options)
		.map(function(o) { return o.value || o.text; })
		.filter(function(v) { return v && v.toLowerCase().indexOf('pilih') === -1; });
""", null) as List<String>

def checkValidatedAndDownloadable = {
	return WebUI.executeJavaScript("""
		var bodyTxt = (document.body.innerText || '').toLowerCase();
		var isValidated = bodyTxt.indexOf('tervalidasi') !== -1 || bodyTxt.indexOf('disahkan') !== -1;
		var dlBtns = Array.from(document.querySelectorAll('button, a')).filter(function(el) {
			var txt = (el.innerText || '').toLowerCase();
			var aria = (el.getAttribute('aria-label') || '').toLowerCase();
			var isUnduh = txt.indexOf('unduh') !== -1 || txt.indexOf('download') !== -1 || aria.indexOf('unduh') !== -1 || aria.indexOf('download') !== -1;
			return isUnduh && !el.disabled && el.getAttribute('aria-disabled') !== 'true';
		});
		return {
			validated: isValidated,
			hasBtn: dlBtns.length > 0,
			btnTexts: dlBtns.map(function(b){ return (b.innerText || b.getAttribute('aria-label') || '').trim(); })
		};
	""", null) as Map
}

Map state = checkValidatedAndDownloadable()
if (state == null || !(state['validated'] == true && state['hasBtn'] == true)) {
	for (String pOpt : periodeOptions) {
		WebUI.executeJavaScript("""
			var sel = document.querySelector('select');
			if (sel) {
				sel.value = arguments[0];
				sel.dispatchEvent(new Event('change', { bubbles: true }));
			}
		""", Arrays.asList(pOpt))
		WebUI.delay(3)
		state = checkValidatedAndDownloadable()
		if (state != null && state['validated'] == true && state['hasBtn'] == true) {
			WebUI.comment("Periode tervalidasi ditemukan: ${pOpt} | Tombol: ${state['btnTexts']}")
			break
		}
	}
}

if (state == null || state['hasBtn'] != true) {
	WebUI.closeBrowser()
	KeywordUtil.markFailed('Tidak ditemukan periode tervalidasi dengan tombol Unduh yang aktif di halaman Laporan.')
	return
}

WebUI.delay(2)

// 4. Catat kondisi folder Downloads sebelum klik unduh
File downloadDir = new File(System.getProperty('user.home'), 'Downloads')
long waktuKlik = System.currentTimeMillis()
Set<String> fileSebelum = (downloadDir.exists() ? (downloadDir.listFiles()?.collect { it.name } ?: []) : []) as Set<String>

// 5. Klik tombol Unduh (prioritaskan Excel/CSV)
def clickDl = WebUI.executeJavaScript("""
	var dlBtns = Array.from(document.querySelectorAll('button, a')).filter(function(el) {
		var txt = (el.innerText || '').toLowerCase();
		var aria = (el.getAttribute('aria-label') || '').toLowerCase();
		var isUnduh = txt.indexOf('unduh') !== -1 || txt.indexOf('download') !== -1 || aria.indexOf('unduh') !== -1 || aria.indexOf('download') !== -1;
		return isUnduh && !el.disabled && el.getAttribute('aria-disabled') !== 'true';
	});
	if (dlBtns.length === 0) return { ok: false };
	var preferred = dlBtns.find(function(b) {
		var t = (b.innerText || '').toLowerCase();
		return t.indexOf('excel') !== -1 || t.indexOf('csv') !== -1;
	}) || dlBtns[0];
	preferred.click();
	return { ok: true, clicked: (preferred.innerText || preferred.getAttribute('aria-label') || '').trim() };
""", null) as Map

if (clickDl == null || clickDl['ok'] != true) {
	WebUI.closeBrowser()
	KeywordUtil.markFailed('Gagal mengklik tombol Unduh di halaman Laporan.')
	return
}

WebUI.comment("Tombol diklik: ${clickDl['clicked']}")

// 6. Tunggu file selesai terunduh ke folder Downloads (maksimal 15 detik)
File downloadedFile = null
for (int s = 0; s < 15; s++) {
	WebUI.delay(1)
	if (downloadDir.exists()) {
		File[] files = downloadDir.listFiles()
		if (files != null) {
			downloadedFile = files.find { File f ->
				f.isFile() &&
				!f.name.endsWith('.crdownload') &&
				!f.name.endsWith('.tmp') &&
				(!fileSebelum.contains(f.name) || f.lastModified() >= (waktuKlik - 2000))
			}
			if (downloadedFile != null) break
		}
	}
}

if (downloadedFile == null) {
	WebUI.closeBrowser()
	KeywordUtil.markFailed("Tombol '${clickDl['clicked']}' sudah diklik, tetapi file baru belum muncul di ${downloadDir.absolutePath} setelah 15 detik.")
	return
}

WebUI.comment("File tervalidasi berhasil didownload ke: ${downloadedFile.absolutePath}")
WebUI.delay(3)
WebUI.closeBrowser()

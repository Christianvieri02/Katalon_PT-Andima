import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.testobject.ConditionType as ConditionType
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.util.KeywordUtil as KeywordUtil
import com.kms.katalon.core.webui.driver.DriverFactory as DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.By as By
import org.openqa.selenium.WebElement as WebElement
import org.openqa.selenium.interactions.Actions as Actions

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

// 2. Verifikasi tampilan ikon notifikasi di sebelah profil pada top header
Boolean notifVisible = WebUI.executeJavaScript("""
	var header = document.querySelector('header') || document.body;
	var candidates = Array.from(header.querySelectorAll('button, a, div, svg')).filter(function(el) {
		if (el.offsetParent === null) return false;
		var rect = el.getBoundingClientRect();
		if (rect.top > 120) return false;
		var cls = (el.getAttribute('class') || '').toLowerCase();
		var aria = (el.getAttribute('aria-label') || '').toLowerCase();
		var title = (el.getAttribute('title') || '').toLowerCase();
		return cls.indexOf('bell') !== -1 || aria.indexOf('notif') !== -1 || title.indexOf('notif') !== -1 || el.querySelector('svg.lucide-bell') !== null;
	});
	return candidates.length > 0;
""", null) as Boolean

if (!notifVisible) {
	KeywordUtil.markFailed('Ikon notifikasi di top header tidak ditemukan atau tidak tampil.')
}
WebUI.delay(3)

// 3. Jika tombol Keluar berada di sidebar yang tertutup, buka navigasi dulu
WebUI.executeJavaScript("""
	var keluar = document.querySelector("button[aria-label='Keluar']");
	if (keluar) {
		var r = keluar.getBoundingClientRect();
		if (r.left < 0) {
			var openBtn = document.querySelector("button[aria-label='Buka navigasi']");
			if (openBtn && openBtn.offsetParent !== null) openBtn.click();
		}
	}
""", null)
WebUI.delay(1)

// Cari tombol Logout/Keluar yang benar-benar terlihat di dalam layar, lalu hover
def driver = DriverFactory.getWebDriver()
WebElement visibleLogout = WebUI.executeJavaScript("""
	var btns = Array.from(document.querySelectorAll('button, a')).filter(function(el) {
		if (el.offsetParent === null) return false;
		var r = el.getBoundingClientRect();
		if (r.width <= 0 || r.height <= 0 || r.left < 0 || r.top < 0) return false;
		var aria = (el.getAttribute('aria-label') || '').toLowerCase();
		var title = (el.getAttribute('title') || '').toLowerCase();
		var txt = (el.innerText || '').toLowerCase();
		var svg = el.querySelector('svg');
		var svgCls = svg ? (svg.getAttribute('class') || '').toLowerCase() : '';
		return aria.indexOf('keluar') !== -1 || aria.indexOf('logout') !== -1 ||
			title.indexOf('keluar') !== -1 || title.indexOf('logout') !== -1 ||
			txt.indexOf('keluar') !== -1 || txt.indexOf('logout') !== -1 ||
			svgCls.indexOf('log-out') !== -1;
	});
	return btns.length > 0 ? btns[0] : null;
""", null) as WebElement

if (visibleLogout == null) {
	def info = WebUI.executeJavaScript("""
		return Array.from(document.querySelectorAll('button')).filter(function(b){ return b.offsetParent !== null; })
			.map(function(b){
				var s = b.querySelector('svg');
				return (b.getAttribute('aria-label')||'') + '|' + (b.getAttribute('title')||'') + '|' + (b.innerText||'').trim() + '|' + (s ? (s.getAttribute('class')||'') : '');
			});
	""", null)
	KeywordUtil.markFailed('Tombol Logout/Keluar yang terlihat tidak ditemukan. Tombol terlihat: ' + info)
	WebUI.closeBrowser()
	return
}

WebUI.executeJavaScript("arguments[0].scrollIntoView({block: 'center'});", Arrays.asList(visibleLogout))
WebUI.delay(1)

String warnaSebelum = visibleLogout.getCssValue('background-color')
TestObject logoutObj = new TestObject('logoutBtn')
logoutObj.addProperty('xpath', ConditionType.EQUALS, "(//button[contains(@aria-label,'Keluar') or contains(normalize-space(.),'Keluar')] | //a[contains(@aria-label,'Keluar') or contains(normalize-space(.),'Keluar')])[1]")
try {
	WebUI.mouseOver(logoutObj)
} catch (Exception ignored) {}
try {
	new Actions(driver).moveToElement(visibleLogout).moveByOffset(1, 1).moveToElement(visibleLogout).pause(java.time.Duration.ofMillis(500)).perform()
} catch (Exception e) {
	WebUI.comment("moveToElement error: ${e.message}")
	def r = WebUI.executeJavaScript("var b = arguments[0].getBoundingClientRect(); return {x: Math.round(b.left + b.width/2), y: Math.round(b.top + b.height/2)};", Arrays.asList(visibleLogout)) as Map
	new Actions(driver).moveToLocation(r.x as int, r.y as int).perform()
}
WebUI.delay(4)

def hoverInfo = WebUI.executeJavaScript("""
	var el = arguments[0];
	var bg = window.getComputedStyle(el).backgroundColor;
	var childBgs = Array.from(el.querySelectorAll('*')).map(function(c) {
		return window.getComputedStyle(c).backgroundColor;
	}).filter(function(c) { return c && c !== 'rgba(0, 0, 0, 0)' && c !== 'transparent'; });
	return {
		bg: bg,
		childBgs: childBgs,
		isHover: el.matches(':hover'),
		cls: el.getAttribute('class') || '',
		txt: (el.innerText || '').trim(),
		aria: el.getAttribute('aria-label') || ''
	};
""", Arrays.asList(visibleLogout)) as Map

String warnaHover = (hoverInfo['bg'] ?: visibleLogout.getCssValue('background-color')) as String
List allBgs = [warnaHover] + ((hoverInfo['childBgs'] ?: []) as List)
WebUI.comment("Tombol Logout: '${hoverInfo['txt']}' (${hoverInfo['aria']}) | isHover=${hoverInfo['isHover']} | sebelum=${warnaSebelum} | hover=${allBgs} | class=${hoverInfo['cls']}")

boolean isRedSolid = false
String matchedRed = warnaHover
for (Object colObj : allBgs) {
	String col = colObj.toString()
	def m = (col =~ /rgba?\((\d+),\s*(\d+),\s*(\d+)/)
	def mOklch = (col =~ /oklch\(\s*([\d.]+)\s+([\d.]+)\s+([\d.]+)/)
	if (m.find()) {
		int r = m.group(1).toInteger()
		int g = m.group(2).toInteger()
		int b = m.group(3).toInteger()
		if (r >= 150 && r > g + 60 && r > b + 60) {
			isRedSolid = true
			matchedRed = col
			break
		}
	} else if (mOklch.find()) {
		double c = mOklch.group(2).toDouble()
		double h = mOklch.group(3).toDouble()
		if (c >= 0.12 && (h <= 40 || h >= 330) && !col.contains('/')) {
			isRedSolid = true
			matchedRed = col
			break
		}
	}
}
if (!isRedSolid || matchedRed == warnaSebelum) {
	KeywordUtil.markFailed("Warna tombol Logout saat hover (${warnaHover}, childBgs=${hoverInfo['childBgs']}, isHover=${hoverInfo['isHover']}) tidak berubah menjadi merah solid (sebelumnya: ${warnaSebelum}). Class: ${hoverInfo['cls']}")
}

WebUI.delay(3)
WebUI.closeBrowser()

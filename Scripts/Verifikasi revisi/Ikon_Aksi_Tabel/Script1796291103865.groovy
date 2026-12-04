import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.testobject.ConditionType as ConditionType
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

WebUI.waitForElementPresent(findTestObject('Page_Create Next App/a_Bukti Dokumen'), GlobalVariable.timeout)

WebUI.delay(3)

// 2. Uji ikon detail (mata) pada tabel di halaman Bukti Dokumen (/evidence)
WebUI.executeJavaScript('var els = document.querySelectorAll("a[href=\'/evidence\']"); for (var i=0; i<els.length; i++) { if (els[i].offsetParent !== null) { els[i].click(); break; } }', 
    null)

WebUI.delay(4)

TestObject ikonMata = findTestObject('Page_Create Next App/svg_lucide lucide-eye (1)')

WebUI.waitForElementClickable(ikonMata, GlobalVariable.timeout)

WebUI.click(ikonMata)

WebUI.delay(4)

TestObject tombolTutup = new TestObject('tombolTutup')

tombolTutup.addProperty('xpath', ConditionType.EQUALS, '//*[@aria-label=\'Tutup\']')

WebUI.waitForElementClickable(tombolTutup, GlobalVariable.timeout)

WebUI.click(tombolTutup)

WebUI.delay(3)

// 3. Cek ikon re-download & badge status di beberapa halaman bertabel
boolean reDownloadClicked = false

boolean badgeClicked = false

List<String> pages = ['/evidence', '/data-upload', '/tax-tracing', '/export-report', '/monthly-closing', '/customer-cost']

List<String> debugBtns = []

for (String href : pages) {
    if (href != '/evidence') {
        WebUI.executeJavaScript(('var els = document.querySelectorAll("a[href=\'' + href) + '\']"); for (var i=0; i<els.length; i++) { if (els[i].offsetParent !== null) { els[i].click(); break; } }', 
            null)

        for (int t = 0; t < 10; t++) {
            String curPath = ((WebUI.executeJavaScript('return window.location.pathname;', null)) as String)

            if (curPath == href) {
                break
            }
            
            WebUI.delay(1)
        }
        
        WebUI.delay(4)

        // Jika halaman memiliki filter/pencarian perusahaan, pilih perusahaan1 agar tabel terisi
        WebUI.executeJavaScript('\n\t\t\tvar inp = document.querySelector("input[name=\'perusahaan\'], input[placeholder*=\'Cari\' i]");\n\t\t\tif (inp && inp.offsetParent !== null) {\n\t\t\t\tinp.click();\n\t\t\t\tvar setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, \'value\').set;\n\t\t\t\tsetter.call(inp, arguments[0]);\n\t\t\t\tinp.dispatchEvent(new Event(\'input\', {bubbles: true}));\n\t\t\t}\n\t\t', 
            Arrays.asList(GlobalVariable.perusahaan1))

        WebUI.delay(2)

        WebUI.executeJavaScript('\n\t\t\tvar btns = Array.from(document.querySelectorAll(\'button\')).filter(function(b) {\n\t\t\t\treturn b.offsetParent !== null && b.innerText.indexOf(arguments[0]) !== -1;\n\t\t\t});\n\t\t\tif (btns.length > 0) btns[0].click();\n\t\t', 
            Arrays.asList(GlobalVariable.perusahaan1))

        WebUI.delay(3)
    }
    
    if (!(reDownloadClicked)) {
        def res = ((WebUI.executeJavaScript('\n\t\t\tvar targets = Array.from(document.querySelectorAll(\'table button, table a\')).filter(function(el) {\n\t\t\t\tif (el.offsetParent === null) return false;\n\t\t\t\tvar aria = (el.getAttribute(\'aria-label\') || \'\').toLowerCase();\n\t\t\t\tvar title = (el.getAttribute(\'title\') || \'\').toLowerCase();\n\t\t\t\tvar txt = (el.innerText || \'\').toLowerCase();\n\t\t\t\tvar hasDlAttr = el.hasAttribute(\'download\');\n\t\t\t\tvar svgCls = Array.from(el.querySelectorAll(\'svg\')).map(function(s){ return s.getAttribute(\'class\') || \'\'; }).join(\' \').toLowerCase();\n\t\t\t\treturn hasDlAttr || svgCls.indexOf(\'download\') !== -1 || svgCls.indexOf(\'file-down\') !== -1 || svgCls.indexOf(\'arrow-down\') !== -1 ||\n\t\t\t\t\tsvgCls.indexOf(\'refresh\') !== -1 || svgCls.indexOf(\'rotate\') !== -1 ||\n\t\t\t\t\taria.indexOf(\'download\') !== -1 || aria.indexOf(\'unduh\') !== -1 || aria.indexOf(\'ulang\') !== -1 ||\n\t\t\t\t\ttitle.indexOf(\'download\') !== -1 || title.indexOf(\'unduh\') !== -1 || title.indexOf(\'ulang\') !== -1 ||\n\t\t\t\t\ttxt.indexOf(\'download\') !== -1 || txt.indexOf(\'unduh\') !== -1;\n\t\t\t});\n\t\t\tif (targets.length > 0) { targets[0].click(); return { ok: true }; }\n\t\t\tvar allBtns = Array.from(document.querySelectorAll(\'table button, table a\')).filter(function(el){ return el.offsetParent !== null; })\n\t\t\t\t.slice(0, 6).map(function(el){\n\t\t\t\t\tvar s = el.querySelector(\'svg\');\n\t\t\t\t\treturn (el.tagName + \'|\' + (el.getAttribute(\'aria-label\')||\'\') + \'|\' + (el.getAttribute(\'title\')||\'\') + \'|\' + (el.innerText||\'\').trim() + \'|\' + (s ? (s.getAttribute(\'class\')||\'\') : \'\'));\n\t\t\t\t});\n\t\t\treturn { ok: false, btns: allBtns };\n\t\t', 
                null)) as Map)

        reDownloadClicked = (res != null && res['ok'] == true)

        if (!(reDownloadClicked) && res != null && res['btns']) {
            debugBtns.add("$href: ${res['btns']}")
        }
    }
    
    if (!(badgeClicked)) {
        badgeClicked = ((WebUI.executeJavaScript('\n\t\t\tvar statusWords = [\'menunggu\', \'tervalidasi\', \'disetujui\', \'ditolak\', \'selesai\', \'pending\', \'valid\', \'approved\', \'rejected\', \'draft\', \'lengkap\'];\n\t\t\tvar badges = Array.from(document.querySelectorAll(\'table td button, table td span, table td div\')).filter(function(el) {\n\t\t\t\tif (el.offsetParent === null) return false;\n\t\t\t\tvar txt = (el.innerText || \'\').trim().toLowerCase();\n\t\t\t\tvar cls = (el.getAttribute(\'class\') || \'\').toLowerCase();\n\t\t\t\tvar isBadgeCls = cls.indexOf(\'rounded-full\') !== -1 || cls.indexOf(\'badge\') !== -1 || cls.indexOf(\'rounded-md\') !== -1;\n\t\t\t\tvar isStatusTxt = statusWords.some(function(w) { return txt === w || txt.indexOf(w) !== -1; });\n\t\t\t\treturn (isBadgeCls && txt.length > 0 && txt.length < 30) || (isStatusTxt && txt.length < 30);\n\t\t\t});\n\t\t\tif (badges.length > 0) { badges[0].click(); return true; }\n\t\t\treturn false;\n\t\t', 
                null)) as Boolean)
    }
    
    WebUI.delay(3)

    if (reDownloadClicked && badgeClicked) {
        break
    }
}

WebUI.comment("Ikon detail: OK | Re-download diklik: $reDownloadClicked | Badge status diklik: $badgeClicked")

if (!(reDownloadClicked) || !(badgeClicked)) {
    KeywordUtil.markFailed("Ikon aksi tabel belum lengkap/gagal diklik -> Re-download: $reDownloadClicked, Badge status: $badgeClicked | Info tombol tabel: $debugBtns")
}

WebUI.delay(3)

WebUI.closeBrowser()


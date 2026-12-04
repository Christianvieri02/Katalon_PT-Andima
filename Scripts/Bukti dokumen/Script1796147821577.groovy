import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.llm.keyword.LlmKeywords as LLM
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testng.keyword.TestNGBuiltinKeywords as TestNGKW
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Keys as Keys

WebUI.openBrowser(null)

WebUI.navigateToUrl(GlobalVariable.baseUrl)

WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id (3)'), GlobalVariable.email)

WebUI.setEncryptedText(findTestObject('Page_Create Next App/input_ (3)'), GlobalVariable.passwordEnc)

WebUI.click(findTestObject('Page_Create Next App/button_LOGIN (2)'))

WebUI.click(findTestObject('Page_Create Next App/a_Bukti Dokumen'))

// Klik ikon mata
WebUI.click(findTestObject('Page_Create Next App/svg_lucide lucide-eye (1)'))

WebUI.delay(2)

// Cari tombol Tutup berdasarkan aria-label
TestObject tombolTutup = new TestObject('tombolTutup')
tombolTutup.addProperty('xpath',
    com.kms.katalon.core.testobject.ConditionType.EQUALS,
    "//*[@aria-label='Tutup']"
)

// Tunggu tombol muncul dan siap diklik
WebUI.waitForElementVisible(tombolTutup, 10)
WebUI.waitForElementClickable(tombolTutup, 10)

// Klik tombol Tutup
WebUI.click(tombolTutup)

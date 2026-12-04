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

WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id (2)'), GlobalVariable.email)

WebUI.setEncryptedText(findTestObject('Page_Create Next App/input_ (2)'), GlobalVariable.passwordEnc)

WebUI.click(findTestObject('Page_Create Next App/button_LOGIN (1)'))

WebUI.click(findTestObject('Page_Create Next App/span_Rekapitulasi Pajak'))

WebUI.click(findTestObject('Page_Create Next App/button_Terapkan Filter'))

TestObject kolomCari1 = findTestObject('Page_Create Next App/input_Cari (2)')
WebUI.waitForElementClickable(kolomCari1, GlobalVariable.timeout)
WebUI.click(kolomCari1)
WebUI.setText(kolomCari1, GlobalVariable.perusahaan1)

TestObject btnPerusahaan1 = andima.Helper.companyButton(GlobalVariable.perusahaan1)
WebUI.waitForElementClickable(btnPerusahaan1, GlobalVariable.timeout)
WebUI.click(btnPerusahaan1)

TestObject kolomCari2 = findTestObject('Page_Create Next App/input_Cari_1')
WebUI.waitForElementClickable(kolomCari2, GlobalVariable.timeout)
WebUI.click(kolomCari2)
WebUI.setText(kolomCari2, GlobalVariable.perusahaan1)

WebUI.waitForElementClickable(btnPerusahaan1, GlobalVariable.timeout)
WebUI.click(btnPerusahaan1)

WebUI.click(findTestObject('Page_Create Next App/button_LOGIN (1)'))

WebUI.click(findTestObject('Page_Create Next App/svg_lucide lucide-eye'))

WebUI.click(findTestObject('Page_Create Next App/svg_lucide lucide-x (1)'))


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

WebUI.openBrowser('')
WebUI.maximizeWindow()

WebUI.navigateToUrl(GlobalVariable.baseUrl)

WebUI.waitForElementVisible(findTestObject('Page_Create Next App/input_nameandima.co.id (5)'), GlobalVariable.timeout)
WebUI.setText(findTestObject('Page_Create Next App/input_nameandima.co.id (5)'), GlobalVariable.email)

WebUI.setEncryptedText(findTestObject('Page_Create Next App/input_ (5)'), GlobalVariable.passwordEnc)

WebUI.click(findTestObject('Page_Create Next App/button_LOGIN (4)'))

WebUI.waitForElementClickable(findTestObject('Page_Create Next App/a_Laporan'), GlobalVariable.timeout)
WebUI.click(findTestObject('Page_Create Next App/a_Laporan'))

TestObject kolomCari = findTestObject('Page_Create Next App/input_Cari (3)')
WebUI.waitForElementClickable(kolomCari, GlobalVariable.timeout)
WebUI.click(kolomCari)
WebUI.setText(kolomCari, GlobalVariable.perusahaan1)

TestObject btnPerusahaan = andima.Helper.companyButton(GlobalVariable.perusahaan1)
WebUI.waitForElementClickable(btnPerusahaan, GlobalVariable.timeout)
WebUI.click(btnPerusahaan)

WebUI.waitForElementClickable(findTestObject('Page_Create Next App/button_Unduh Excel (.xlsx)'), GlobalVariable.timeout)
WebUI.click(findTestObject('Page_Create Next App/button_Unduh Excel (.xlsx)'))

WebUI.waitForElementClickable(findTestObject('Page_Create Next App/button_Unduh CSV (.csv)'), GlobalVariable.timeout)
WebUI.click(findTestObject('Page_Create Next App/button_Unduh CSV (.csv)'))

WebUI.waitForElementClickable(findTestObject('Page_Create Next App/button_Keluar'), GlobalVariable.timeout)
WebUI.click(findTestObject('Page_Create Next App/button_Keluar'))

WebUI.closeBrowser()


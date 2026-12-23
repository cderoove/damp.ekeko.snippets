package test.damp.ekeko.snippets;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.net.URL;

import org.eclipse.core.runtime.FileLocator;
import org.eclipse.core.runtime.URIUtil;
import org.junit.BeforeClass;
import org.junit.Test;
import org.osgi.framework.Bundle;
import org.osgi.framework.FrameworkUtil;

import test.damp.EkekoTestHelper;
import ccw.util.osgi.ClojureOSGi;
import damp.ekeko.EkekoPlugin;
import damp.ekeko.snippets.EkekoSnippetsPlugin;

public class EkekoSnippetsTest {

	private static Bundle myBundle;
	private static Bundle ekekoBundle;


	static {
		myBundle = FrameworkUtil.getBundle(EkekoSnippetsTest.class);
		ekekoBundle = FrameworkUtil.getBundle(EkekoTestHelper.class);

	}

	
	public static File getResourceFile(String relativePath) throws Exception {
		return EkekoTestHelper.getFileFromBundle(myBundle, relativePath);
	}
	
	
	@BeforeClass
	public static void ensureTestCasesExist() throws Exception {
		EkekoTestHelper.ensureProjectImported(myBundle, "/resources/", "Ekeko-JDT");
		EkekoTestHelper.ensureProjectImported(myBundle, "/resources/", "TestCase-EkekoX-Matching");
		EkekoTestHelper.ensureProjectImported(myBundle, "/resources/", "TestCase-TypeParameters");
		ensurePMARtProjectImported("6 - JHotDraw v5.1");
		ensurePMARtProjectImported("10 - Nutch v0.4");
	}

	private static void ensurePMARtProjectImported(String projectName) throws Exception {
		// The names of these projects contain spaces, which EkekoTestHelper.getFileFromBundle does not support
		URL url = FileLocator.resolve(myBundle.getResource("/resources/P-MARt/" + projectName + "/.project"));
		EkekoTestHelper.ensureProjectImported(URIUtil.toFile(URIUtil.toURI(url)));
	}

	@Test
	public void testPluginID() {
		assertEquals(EkekoSnippetsPlugin.PLUGIN_ID, "damp.ekeko.snippets.plugin");		
	}

	@Test 
	public void testRequireEkekoSnippets() {
		ClojureOSGi.require(myBundle, "damp.ekeko.snippets");
	}

	@Test 
	public void testEkekoSnippetsMatching() {
		EkekoTestHelper.testClojureNamespace(myBundle, "test.damp.ekeko.snippets.matching");
	}
	
	@Test 
	public void testEkekoSnippetsOperators() {
		EkekoTestHelper.testClojureNamespace(myBundle, "test.damp.ekeko.snippets.operators");
	}

	@Test 
	public void testGeneticSearch() {
		EkekoTestHelper.testClojureNamespace(myBundle, "test.damp.ekeko.snippets.geneticsearch");
	}
	
	@Test 
	public void testEkekoSnippetsParsing() {
		EkekoTestHelper.testClojureNamespace(myBundle, "test.damp.ekeko.snippets.parsing");
	}

	@Test 
	public void testChaQDemo() {
		EkekoTestHelper.testClojureNamespace(myBundle, "test.damp.ekeko.snippets.chaq");
	}

	@Test 
	public void testSSBSE2016Templates() {
		EkekoTestHelper.testClojureNamespace(myBundle, "test.damp.ekeko.snippets.ssbse");
	}

	@Test 
	public void testSCAM2014Demo() {
		EkekoTestHelper.testClojureNamespace(myBundle, "test.damp.ekeko.snippets.scam2014");
	}

	
	

	/*
	//disabled because exception is not caught by junit 
	@Test 
	public void testOpenAndMatchSavedTemplates() {
		//should run in UI thread
		Display.getDefault().syncExec(new Runnable() {
			@Override
			public void run() {
				try {
					File templateFile = EkekoTestHelper.getFileFromBundle(myBundle, "/resources/Templates/emptyclass.ekxt");
					IFileStore fileStore = EFS.getLocalFileSystem().getStore(templateFile.toURI());
					IWorkbenchPage page = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
					IEditorPart openedEditor = IDE.openEditorOnFileStore(page, fileStore); 
					if(!(openedEditor instanceof TemplateEditor)) 
						throw new Exception("Template file was not opened in correct editor: " + openedEditor.toString());
					TemplateEditor templateEditor = (TemplateEditor) openedEditor;
					templateEditor.runQuery();
				}
				catch(Exception ex) {
					//evil, but need to communicate exceptions to junit runner
					Thread t = Thread.currentThread();
					t.getUncaughtExceptionHandler().uncaughtException(t, ex);
				}
			}
		});
	}

*/



}
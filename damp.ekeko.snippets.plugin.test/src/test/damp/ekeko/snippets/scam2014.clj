(ns 
  ^{:doc "Test suite to ensure that the SCAM type parameterization demo continues working."
    :author "Coen De Roover"}
  test.damp.ekeko.snippets.scam2014
  (:refer-clojure :exclude [== type declare record?])
  (:require  [clojure.core.logic :exclude [is] :as l])
  (:require [damp.ekeko 
             [snippets :as snippets]])
  (:require [damp.ekeko.snippets 
             [querying :as querying]
             [persistence :as persistence]
             [transformation :as transformation]
             [rewriting2 :as rewriting2]
             ])
  (:require [damp.ekeko.workspace [workspace :as ws]])
  (:require [test.damp [ekeko :as test]])
  (:import [org.eclipse.core.resources IMarker IResource IncrementalProjectBuilder])
  (:use clojure.test))


(defn
  slurp-from-resource
  [pathrelativetobundle]
  (persistence/slurp-snippet (test.damp.ekeko.snippets.EkekoSnippetsTest/getResourceFile pathrelativetobundle)))

(deftest
  ^{:doc "scam_demo1.ekx"}
  match-demo1
  (let [snippet (transformation/transformation-lhs (slurp-from-resource "/resources/EkekoX-Specifications/scam-demo/scam_demo1.ekx"))]
    (is (= 93 (count (snippets/query-by-snippetgroup snippet))))))

(deftest
  ^{:doc "scam_demo2.ekx"}
  match-demo2
  (let [snippet (transformation/transformation-lhs (slurp-from-resource "/resources/EkekoX-Specifications/scam-demo/scam_demo2.ekx"))]
    (is (= 94 (count (snippets/query-by-snippetgroup snippet))))))

(deftest
  ^{:doc "scam_demo3.ekx"}
  match-demo3
  (let [snippet (transformation/transformation-lhs  (slurp-from-resource "/resources/EkekoX-Specifications/scam-demo/scam_demo3.ekx"))]
    (is (= 136 (count (snippets/query-by-snippetgroup snippet))))))

(defn-
  copy-project
  "Copies the workspace project with the given name to a new workspace project."
  [name copyname]
  (let [project (ws/workspace-project-named name)
        description (.getDescription project)]
    (.setName description copyname)
    (.setLocation description nil)
    (.copy project description true nil)
    (ws/workspace-wait-for-builds-to-finish)
    (ws/workspace-project-named copyname)))

(defn-
  count-occurrences
  "Counts the occurrences of a string in the Java files of the given project."
  [project string]
  (reduce + 
          (for [file (file-seq (.toFile (.getLocation project)))
                :when (.endsWith (.getName file) ".java")]
            (count (re-seq (re-pattern (java.util.regex.Pattern/quote string)) (slurp file))))))

(defn-
  compilation-errors
  [project]
  (filter (fn [marker] (= IMarker/SEVERITY_ERROR (.getAttribute marker IMarker/SEVERITY -1)))
          (.findMarkers project "org.eclipse.jdt.core.problem" true IResource/DEPTH_INFINITE)))

(deftest
  ^{:doc "Transforming with scam_demo3.ekx adds a type argument to the field, the return type of the getter, 
          and the parameter type of the setter in each of the 136 matches. 
          Transforms a copy, as the original project resides in the sources of this plugin."}
  transform-demo3
  (let [copyname "TestCase-TypeParameters-Transformed"
        project (copy-project "TestCase-TypeParameters" copyname)]
    (try
      (let [before (count-occurrences project "EntityIdentifier<")]
        (test/against-project-named 
          copyname
          false
          (fn []
            (rewriting2/apply-transformation 
              (slurp-from-resource "/resources/EkekoX-Specifications/scam-demo/scam_demo3.ekx"))))
        (.refreshLocal project IResource/DEPTH_INFINITE nil)
        (.build project IncrementalProjectBuilder/FULL_BUILD nil)
        (is (= (* 3 136) (- (count-occurrences project "EntityIdentifier<") before)))
        (is (empty? (compilation-errors project))))
      (finally
        (.delete project true true nil)))))

;; Test suite
  ;; ----------

(deftest
   test-suite 
   (let [demoproject "TestCase-TypeParameters"]
     (test/against-project-named demoproject false match-demo1)
     (test/against-project-named demoproject false match-demo2)
     (test/against-project-named demoproject false match-demo3)
     (transform-demo3)
     )
   )

(defn 
  test-ns-hook 
  []
  (test/with-ekeko-disabled test-suite))


(comment  
  ;;Example repl session 
  (run-tests)
  )
  


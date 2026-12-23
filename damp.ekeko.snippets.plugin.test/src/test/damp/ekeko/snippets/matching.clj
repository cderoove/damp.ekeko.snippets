(ns 
  ^{:doc "Test suite for matching strategies of snippets."
    :author "Coen De Roover"}
  test.damp.ekeko.snippets.matching
  (:refer-clojure :exclude [== type declare record?])
  (:require  [clojure.core.logic :exclude [is] :as l])
  (:require [damp.ekeko.snippets 
             [querying :as querying]
             [snippet :as snippet]
             [snippetgroup :as snippetgroup]
             [matching :as matching]
             [parsing :as parsing]
             [util :as util]
             [persistence :as persistence]
             ])
  (:require [test.damp [ekeko :as test]])
  (:require [damp.ekeko.jdt 
             [astnode :as astnode]
             [ast :as ast]
             ])
  (:require [damp.ekeko 
             [logic :as el]
             [snippets :as snippets]])
  (:use clojure.test))



(defn
  snippetgroup-from-resource
  [pathrelativetobundle]
  (persistence/slurp-snippet (test.damp.ekeko.snippets.EkekoSnippetsTest/getResourceFile pathrelativetobundle)))


;; Matching Strategy: defaults (exact)
;; -----------------------------------

;; ASTNodes in general

(deftest
  ^{:doc "For all nodes n, n should be included in the matches for snippet(n)."}
  exactmatch-node 
  (let [nodes 
        (map first 
             (damp.ekeko/ekeko [?ast] (l/fresh [?kind] (ast/ast ?kind ?ast))))
        snippets
        (map matching/jdt-node-as-snippet nodes)]
    (doseq [[node snippet] (map vector nodes snippets)]
      (is (some #{node} (map first (snippets/query-by-snippet snippet)))))))
    

;; Persisted templates 
(deftest 
  ^{:doc "There are 11 class declarations in the project, of which 7 have a superclass.
          The template has a meta-variable for its superclass, which does not match an absent one."}
  match-persisted-anyclass
  (let [snippet (snippetgroup-from-resource "/resources/EkekoX-Specifications/anyclass.ekt")]
    (is (= 7 (count (snippets/query-by-snippetgroup snippet))))))


(deftest 
  ^{:doc "The anymethod.ekt template matches all non-constructor method declarations."}
  match-persisted-anymethod
  (let [ms-by-query 
        (count (damp.ekeko/ekeko [?m] 
                                 (l/fresh [?val]
                                        (ast/ast :MethodDeclaration ?m)
                                        (ast/has :constructor ?m ?val)
                                        (ast/value-raw ?val false))))
        snippet
        (snippetgroup-from-resource "/resources/EkekoX-Specifications/anymethod.ekt")
        ms-by-snippet
        (count (snippets/query-by-snippetgroup snippet))]
    (is (= ms-by-query ms-by-snippet))))


(deftest 
  ^{:doc "Template for main method. Set matching on modifiers list.
          Modifiers in template are in opposite order of those in base program.
          One modifier replaced by wildcard.
          There should only be one solution, as the match for the non-wilcad modifier 
          leaves only one remaining modifier to be matched against."}
  match-setmatchedmodifiers
  (let [snippet (snippetgroup-from-resource "/resources/EkekoX-Specifications/setmatchedmodifiers.ekt")]
    (is (= 1 (count (snippets/query-by-snippetgroup snippet))))))



(deftest
  ^{:doc "Template for orimplicit matching directive on method invocation receiver this expresssions."}
  match-orimplicit
  (let [snippet (snippetgroup-from-resource "/resources/EkekoX-Specifications/orimplicit.ekt")]
    (is (= 3 (count (snippets/query-by-snippetgroup snippet))))))

(deftest
  ^{:doc "Template for orsimple matching directive on qualfied types."}
  match-orsimple
  (let [snippet (snippetgroup-from-resource "/resources/EkekoX-Specifications/orsimple.ekt")]
    (is (= 3 (count (into #{} (snippets/query-by-snippetgroup snippet)))))))

(deftest
  ^{:doc "Template for referredby matching directive several children of a field declaration."}
  match-referredby
  (let [snippet (snippetgroup-from-resource "/resources/EkekoX-Specifications/referredby.ekt")]
    (is (= 1 (count (snippets/query-by-snippetgroup snippet))))))

(deftest
  ^{:doc "Template for invokes matching directive on invocation template, argument bound by method template."}
  match-invokes
  (let [snippet (snippetgroup-from-resource "/resources/EkekoX-Specifications/invokes.ekt")]
    (is (= 8 (count (snippets/query-by-snippetgroup snippet))))))

(deftest
  ^{:doc "Template for invoked-by matching directive on method declaration template, argument bound by invocation template."}
  match-invokedby
  (let [snippet (snippetgroup-from-resource "/resources/EkekoX-Specifications/invokedby.ekt")]
    (is (= 8 (count (snippets/query-by-snippetgroup snippet))))))

        
(deftest
  ^{:doc "Template for the subtype matching directives on a type reference."}
  match-subtype
  (let [snippet (snippetgroup-from-resource "/resources/EkekoX-Specifications/subtype.ekt")]
    (is (= 7 (count (snippets/query-by-snippetgroup snippet))))))

;; Matching Strategy: regexp
;; -------------------------


(deftest 
  match-regexp-oneormore
  ^{:doc 
    "Contains an [?unbound.addComponent(...);]@[(multiplicity +)] invocation, of which there is only a sequence
     in method TestCase.runTest from the CompositeVisitor project."}
  (let [results
        (snippets/query-by-snippetgroup 
          (snippetgroup-from-resource "/resources/EkekoX-Specifications/regexp_oneormore.ekt"))]
    (is (= 1 (count results)))))
                    
;; Test suite
  ;; ----------

(deftest
   test-suite 
   (let [testproject "TestCase-JDT-CompositeVisitor"
         matchproject "TestCase-EkekoX-Matching"]
     (test/against-project-named testproject false exactmatch-node)
     (test/against-project-named testproject false match-persisted-anyclass)
     (test/against-project-named testproject false match-persisted-anymethod)
     (test/against-project-named testproject false match-regexp-oneormore)
     (test/against-project-named testproject false match-setmatchedmodifiers)
     (test/against-project-named matchproject false match-orimplicit)
     (test/against-project-named matchproject false match-orsimple)
     (test/against-project-named testproject false match-referredby)
     (test/against-project-named testproject false match-invokes)
     (test/against-project-named testproject false match-invokedby)
     (test/against-project-named testproject false match-subtype)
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
  


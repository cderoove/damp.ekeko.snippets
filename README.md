# Ekeko/X 
Ekeko/X (*aka damp.ekeko.snippets*) is an Eclipse plugin for transforming Java programs. Its transformation specifications consist of a left-hand side and a right-hand side component. The left-hand side component identifies the subjects of the transformation, while the right-hand side component defines how each identified subject should be rewritten. 

Ekeko/X specifications are decidedly **template**-based. On the **left-hand side**, code templates are used to specify the structural (i.e., instructions and their organization) as well as the behavioral (i.e., the order in which instructions are executed at run-time and the values instructions operate on) characteristics of the intended transformation subjects. This requires a rich, inter-procedural matching semantics. On the **right-hand side**, code templates exemplify the changes to each subject. 

Ekeko/X owes its peculiar name to our meta-programming library for Clojure on which it is founded. This library, called [Ekeko](https://github.com/cderoove/damp.ekeko/tree/master/EkekoPlugin), enables implementing Eclipse plugins as functional programs in which logic queries are embedded seamlessly. 

## Automated template generalization and refinement + experiments

To assist Ekeko/X users in writing templates, the tool also provides a search-based approach to automatically generalize/refine a template, such that it produces a given desired set of source code snippets. Usage information, as well as how to [reproduce the experiments]((https://github.com/cderoove/damp.ekeko.snippets/blob/master/damp.ekeko.snippets.plugin/src/damp/ekeko/snippets/geneticsearch/README.md)) that evaluate the approach are available in the [genetic algorithm documentation](https://github.com/cderoove/damp.ekeko.snippets/blob/master/damp.ekeko.snippets.plugin/src/damp/ekeko/snippets/geneticsearch/README.md).

[Download experiment data](http://soft.vub.ac.be/~tmoldere/ekekox/experiment%20data.zip) (161 MB)

## Demo

The following screencast provides a brief overview of Ekeko/X:

[![Ekeko/X Overview](https://raw.githubusercontent.com/cderoove/damp.ekeko.snippets/master/damp.ekeko.snippets.plugin/resources/ekekox-movie.png)](https://www.youtube.com/watch?v=jfek-paI9Ns)

Example program transformations can be found in directory [damp.ekeko.snippets.plugin.test/resources/TestCase-JDT-CompositeVisitor-Templates](
https://github.com/cderoove/damp.ekeko.snippets/tree/master/damp.ekeko.snippets.plugin.test/resources/TestCase-JDT-CompositeVisitor-Templates). 

For our SCAM14 submission, the relevant files start with a ``chaqdemo_`` prefix. Opening these files from within Eclipse launches the transformation editor on them. The program under transformation can be found at [csmrwcrecase.zip](http://soft.vub.ac.be/~resteven/).

## Installation

Ekeko/X runs in [Eclipse](http://www.eclipse.org) 2026-12 on Java 25. Older versions of Eclipse are no longer supported.

Install it from a build of the update site (see below): choose `Help > Install New Software... > Add... > Archive...`, select the zip file of the update site, and install "Ekeko/X". The update site includes [Ekeko](https://github.com/cderoove/damp.ekeko), on which Ekeko/X depends.

The projects to query or transform should have a Java compliance level of 1.8 or higher (`Properties > Java Compiler`). Eclipse no longer resolves types and invocations in projects with an older compliance level, so directives such as `invokes`, `refers-to` and `type` do not match anything in them.

## Building from source

Building requires [Maven](https://maven.apache.org) and JDK 25, with `JAVA_HOME` pointing to the latter. Build Ekeko first, as Ekeko/X retrieves it from the local Maven repository:

    cd damp.ekeko
    mvn install -DskipTests
    cd ../damp.ekeko.snippets
    mvn package -DskipTests

This creates the update site in `damp.ekeko.snippets.repository/target/`, as a directory and as a zip file.

Use `mvn verify` to run the tests as well. They start an Eclipse workbench, and hence require a display.


## License  

Copyright © 2013-2016 Ekeko/X contributors: 

* [Coen De Roover](http://soft.vub.ac.be/~cderoove/)
* [Tim Molderez](http://timmolderez.be)
* [Siltvani](siltvani@vub.ac.be)


Distributed under the Eclipse Public License.

External dependencies:

* Eclipse plugin [Ekeko](https://github.com/cderoove/damp.ekeko/tree/master/EkekoPlugin) (Eclipse Public License)
  

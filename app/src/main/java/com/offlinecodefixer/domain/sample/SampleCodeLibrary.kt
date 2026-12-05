package com.offlinecodefixer.domain.sample

import com.offlinecodefixer.domain.model.Language

object SampleCodeLibrary {
    fun sampleFor(language: Language): String = when (language) {
        Language.PYTHON -> """
            import math
            
            def greet(name)
            	if name = "World":
                    retrun "Hello, " + name
                    print("Unreachable")
            
            print(greet("Alice")
        """.trimIndent()
        Language.JAVASCRIPT -> """
            functoin checkUser(age) {
                const unused = 42
                if (age == 18) {
                    console.log("Adult")
                }
                try {
                    doWork();
                } catch (e) {}
            }
        """.trimIndent()
        Language.JAVA -> """
            import java.util.List;
            
            pubilc class Main {
                public static void main(String[] args) {
                    int x = 5
                    if (x = 5) {
                        System.out.println("Five")
                    }
                    try {
                        risky();
                    } catch (Exception e) {}
                }
            }
        """.trimIndent()
        Language.KOTLIN -> """
            import kotlin.math.PI
            
            fnu main() {
                val x = 10
                if (x = 10) {
                    println("Ten")
                }
                try {
                    runTask()
                } catch (e: Exception) {}
            }
        """.trimIndent()
        Language.JSON -> """
            {
              name: 'OfflineCodeFixer',
              "version": 1
              "offline": true,
            }
        """.trimIndent()
        Language.HTML -> """
            <div class=card>
              <center>Welcome</center>
              <p>Hello world
            </div>
        """.trimIndent()
    }
}

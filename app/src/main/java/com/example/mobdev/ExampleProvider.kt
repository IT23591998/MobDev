package com.example.mobdev

data class CodeExample(val title: String, val code: String)

object ExampleProvider {
    fun getExamples(language: String): List<CodeExample> {
        return when (language.lowercase()) {
            "python" -> listOf(
                CodeExample("Variables", "name = \"MobDev\"\nage = 1\nprint(f\"Hello {name}, you are {age} year old\")"),
                CodeExample("If/Else", "x = 10\nif x > 5:\n    print(\"Big\")\nelse:\n    print(\"Small\")"),
                CodeExample("For Loop", "for i in range(5):\n    print(f\"Count: {i}\")"),
                CodeExample("Functions", "def greet(name):\n    return f\"Hi {name}\"\n\nprint(greet(\"User\"))")
            )
            "java" -> listOf(
                CodeExample("Variables", "public class Main {\n  public static void main(String[] args) {\n    String name = \"MobDev\";\n    int age = 1;\n    System.out.println(name + \" is \" + age);\n  }\n}"),
                CodeExample("If/Else", "public class Main {\n  public static void main(String[] args) {\n    int x = 10;\n    if (x > 5) {\n      System.out.println(\"Big\");\n    } else {\n      System.out.println(\"Small\");\n    }\n  }\n}"),
                CodeExample("For Loop", "public class Main {\n  public static void main(String[] args) {\n    for (int i = 0; i < 5; i++) {\n      System.out.println(\"Count: \" + i);\n    }\n  }\n}")
            )
            "javascript" -> listOf(
                CodeExample("Variables", "let name = \"MobDev\";\nconst version = 1;\nconsole.log(name + \" v\" + version);"),
                CodeExample("If/Else", "let x = 10;\nif (x > 5) {\n  console.log(\"Big\");\n} else {\n  console.log(\"Small\");\n}"),
                CodeExample("For Loop", "for (let i = 0; i < 5; i++) {\n  console.log(\"Count: \" + i);\n}"),
                CodeExample("Functions", "function greet(name) {\n  return \"Hi \" + name;\n}\nconsole.log(greet(\"User\"));")
            )
            "cpp" -> listOf(
                CodeExample("Variables", "#include <iostream>\nusing namespace std;\n\nint main() {\n  int myNum = 15;\n  cout << myNum;\n  return 0;\n}"),
                CodeExample("For Loop", "#include <iostream>\nusing namespace std;\n\nint main() {\n  for (int i = 0; i < 5; i++) {\n    cout << i << \"\\n\";\n  }\n  return 0;\n}")
            )
             "html" -> listOf(
                CodeExample("Basic Page", "<!DOCTYPE html>\n<html>\n<body>\n<h1>My First Heading</h1>\n<p>My first paragraph.</p>\n</body>\n</html>"),
                CodeExample("Button", "<button type=\"button\" onclick=\"alert('Hello!')\">Click Me!</button>"),
                CodeExample("Input", "<input type=\"text\" value=\"Type here\">")
            )
            "c" -> listOf(
                CodeExample("Variables", "#include <stdio.h>\nint main() {\n  int myNum = 15;\n  printf(\"%d\", myNum);\n  return 0;\n}"),
                CodeExample("If/Else", "#include <stdio.h>\nint main() {\n  if (20 > 18) {\n    printf(\"20 is greater than 18\");\n  }\n  return 0;\n}")
            )
            "csharp" -> listOf(
                CodeExample("Variables", "using System;\nclass Program {\n  static void Main() {\n    string name = \"MobDev\";\n    Console.WriteLine(name);\n  }\n}"),
                CodeExample("For Loop", "using System;\nclass Program {\n  static void Main() {\n    for (int i = 0; i < 5; i++) {\n      Console.WriteLine(\"Count: \" + i);\n    }\n  }\n}")
            )
            "go" -> listOf(
                 CodeExample("Variables", "package main\nimport \"fmt\"\n\nfunc main() {\n  var i, j int = 1, 2\n  fmt.Println(i, j)\n}"),
                 CodeExample("For Loop", "package main\nimport \"fmt\"\n\nfunc main() {\n  for i := 0; i < 5; i++ {\n    fmt.Println(i)\n  }\n}")
            )
            "rust" -> listOf(
                 CodeExample("Variables", "fn main() {\n    let x = 5;\n    println!(\"The value of x is: {}\", x);\n}"),
                 CodeExample("Loop", "fn main() {\n    for x in 0..5 {\n        println!(\"Count: {}\", x);\n    }\n}")
            )
            "swift" -> listOf(
                 CodeExample("Variables", "var myVariable = 42\nmyVariable = 50\nlet myConstant = 42\nprint(myVariable)"),
                 CodeExample("Loop", "let names = [\"Anna\", \"Alex\", \"Brian\", \"Jack\"]\nfor name in names {\n    print(\"Hello, \\(name)!\")\n}")
            )
            "kotlin" -> listOf(
                 CodeExample("Variables", "fun main() {\n    val name = \"MobDev\"\n    println(\"Hello \$name\")\n}"),
                 CodeExample("Loop", "fun main() {\n    for (i in 1..5) {\n        println(i)\n    }\n}")
            )
            "php" -> listOf(
                 CodeExample("Variables", "<?php\n\$txt = \"Hello world!\";\necho \$txt;\n?>"),
                 CodeExample("If/Else", "<?php\n\$t = date(\"H\");\nif (\$t < \"20\") {\n  echo \"Have a good day!\";\n}\n?>")
            )
             "ruby" -> listOf(
                 CodeExample("Variables", "name = \"MobDev\"\nputs \"Hello #{name}\""),
                 CodeExample("Loop", "5.times do |i|\n  puts \"Count: #{i}\"\nend")
            )
            "bash" -> listOf(
                 CodeExample("Variables", "NAME=\"MobDev\"\necho \"Hello \$NAME\""),
                 CodeExample("Loop", "for i in {1..5}\ndo\n   echo \"Count \$i\"\ndone")
            )
            "perl" -> listOf(
                 CodeExample("Variables", "my \$name = \"MobDev\";\nprint \"Hello \$name\\n\";"),
                 CodeExample("Loop", "for (my \$i=0; \$i < 5; \$i++) {\n   print \"\$i\\n\";\n}")
            )
            "lua" -> listOf(
                 CodeExample("Variables", "local x = 10\nprint(x)"),
                 CodeExample("Loop", "for i = 1, 5 do\n  print(i)\nend")
            )
            "r" -> listOf(
                 CodeExample("Variables", "name <- \"MobDev\"\nprint(name)"),
                 CodeExample("Loop", "for (x in 1:5) {\n  print(x)\n}")
            )
            "sql" -> listOf(
                 CodeExample("Select", "SELECT * FROM Users;"),
                 CodeExample("Create Table", "CREATE TABLE Persons (\n    PersonID int,\n    LastName varchar(255),\n    FirstName varchar(255)\n);")
            )
            "haskell" -> listOf(
                 CodeExample("Variables", "main = do\n  let x = 5\n  print x"),
                 CodeExample("Function", "add :: Int -> Int -> Int\nadd x y = x + y\n\nmain = print (add 2 3)")
            )
             "dart" -> listOf(
                 CodeExample("Variables", "void main() {\n  var name = 'MobDev';\n  print(name);\n}"),
                 CodeExample("Loop", "void main() {\n  for (var i = 0; i < 5; i++) {\n    print(i);\n  }\n}")
            )
            else -> listOf(
                CodeExample("Hello World", "print(\"Hello World\")")
            )
        }
    }
}

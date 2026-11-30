# ❤️ I Love PDF – Core Java & Design Patterns

A practical Core Java project inspired by [I Love PDF](https://www.ilovepdf.com/), developed to understand how software architecture evolves from tightly coupled code to loosely coupled, extensible applications.

The primary objective is to explore different approaches to implementing file conversion functionality using OOP concepts, abstraction, inheritance, interfaces, composition, and design principles.

## 🎯 Project Objectives

- Understand tightly coupled and loosely coupled architectures.
- Implement abstraction using abstract classes and interfaces.
- Understand inheritance vs composition.
- Apply runtime polymorphism.
- Reduce dependencies between classes.
- Design an extensible architecture.
- Understand and implement the Open/Closed Principle (OCP).

---

# 1. First Approach – Without Abstraction

**Architecture: Tightly Coupled**

In the first approach, the `MessageConverter` class directly creates objects of `PdfConverter` and `WordConverter` using the `new` keyword.

### Architecture

```text
             MyApplication
                   |
                   v
            MessageConverter
                   |
             if / else if
                   |
          +--------+--------+
          |                 |
          v                 v
     PdfConverter      WordConverter
          |                 |
          v                 v
      convert()          convert()
```

### Implementation

**MyApplication.java**

```java
import java.util.Scanner;

public class MyApplication {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // UI Layer
        System.out.println("Enter file: ");
        String file = sc.nextLine();

        System.out.println("Enter file extension (pdf, word): ");
        String type = sc.nextLine();

        MessageConverter m = new MessageConverter();
        String result = m.convertMessage(file, type);

        if (result != null) {
            System.out.println("Successfully converted...!!");
            System.out.println(result);
        } else {
            System.out.println("Not converted...!! Try again.");
        }

        sc.close();
    }
}
```

**MessageConverter.java**

```java
public class MessageConverter {

    public String convertMessage(String file, String type) {

        String result = null;

        if (type.equalsIgnoreCase("pdf")) {

            PdfConverter p = new PdfConverter();
            result = p.convert(file);

        } else if (type.equalsIgnoreCase("word")) {

            WordConverter w = new WordConverter();
            result = w.convert(file);

        }

        return result;
    }
}
```

**PdfConverter.java**

```java
public class PdfConverter {

    public String convert(String file) {
        return "<pdf> " + file + " </pdf>";
    }
}
```

**WordConverter.java**

```java
public class WordConverter {

    public String convert(String file) {
        return "<word> " + file + " </word>";
    }
}
```

### Problems with this approach

1. `MessageConverter` directly depends on concrete converter classes.
2. Object creation and business logic are mixed.
3. Adding a new converter requires modifying `MessageConverter`.
4. Every new conversion type introduces additional conditional statements.

**Technical observation:**

This design violates the Open/Closed Principle because the existing `MessageConverter` class must be modified whenever a new conversion type is introduced.

---

# 2. Second Approach – Using Abstract Class

**Architecture: Abstraction + Inheritance + Factory Pattern**

In the second approach, we introduce an abstract class called `MessageAbstract`.

It defines a common contract that every converter must implement.

### Architecture

```text
                MyApplication
                      |
                      v
               MessageConverter
                      |
                      v
                MessageFactory
                      |
                getObj(type)
                      |
             +--------+--------+
             |                 |
             v                 v
        PdfConverter      WordConverter
             |                 |
             +--------+--------+
                      |
                      v
                MessageAbstract
                 (Abstract Class)
                      |
                 convert(file)
```

### 2.1 MessageAbstract.java

```java
abstract class MessageAbstract {

    public abstract String convert(String file);

}
```

**Explanation:**

- An abstract class provides a common abstraction.
- The abstract method `convert()` defines what every converter must implement.
- Child classes provide their own implementation through method overriding.

### 2.2 MyApplication.java

```java
import java.util.Scanner;

public class MyApplication {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // UI Layer
        System.out.println("Enter file: ");
        String file = sc.nextLine();

        System.out.println("Enter file extension (pdf, word): ");
        String type = sc.nextLine();

        MessageConverter m = new MessageConverter();
        String result = m.convertMessage(file, type);

        if (result != null) {
            System.out.println("Successfully converted...!!");
            System.out.println(result);
        } else {
            System.out.println("Not converted...!! Try again.");
        }

        sc.close();
    }
}
```

### 2.3 MessageConverter.java

```java
public class MessageConverter {

    public String convertMessage(String file, String type) {

        MessageAbstract obj = MessageFactory.getObj(type);

        if (obj == null) {
            return null;
        }

        return obj.convert(file);
    }
}
```

### 2.4 MessageFactory.java

```java
public class MessageFactory {

    public static MessageAbstract getObj(String type) {

        MessageAbstract convertObj;

        if (type.equalsIgnoreCase("pdf")) {

            convertObj = new PdfConverter();

        } else if (type.equalsIgnoreCase("word")) {

            convertObj = new WordConverter();

        } else {

            convertObj = null;

        }

        return convertObj;
    }
}
```

### 2.5 PdfConverter.java

```java
public class PdfConverter extends MessageAbstract {

    @Override
    public String convert(String file) {

        return "<pdf> " + file + " </pdf>";

    }
}
```

### 2.6 WordConverter.java

```java
public class WordConverter extends MessageAbstract {

    @Override
    public String convert(String file) {

        return "<word> " + file + " </word>";

    }
}
```

### Advantages

1. `MessageConverter` now depends on an abstraction instead of concrete converter classes.
2. Runtime polymorphism allows different converter implementations.
3. Common behavior can be shared through the abstract class.
4. Object creation is separated into `MessageFactory`.

### Limitations

There is still a coupling issue inside `MessageFactory`.

Suppose we want to introduce an Excel converter.

We must modify the factory:

```java
else if (type.equalsIgnoreCase("excel")) {
    convertObj = new ExcelConverter();
}
```

Therefore, even though we introduced abstraction, the factory still knows about every concrete implementation.

**Technical observation:**

Abstraction reduces direct dependency between `MessageConverter` and concrete converter classes, but the factory still has a dependency on concrete implementations.

---

# 3. Third Approach – Using Interface with Composition

**Architecture: Interface + Composition + Runtime Polymorphism**

In this approach, we introduce an interface called `IMessageConvert`.

Instead of extending an abstract class, concrete converters implement the interface.

### Architecture

```text
                MyApplication
                      |
                      v
               MessageConverter
                      |
                      v
                MessageFactory
                      |
                getObj(type)
                      |
             +--------+--------+
             |                 |
             v                 v
        PdfConverter      WordConverter
             |                 |
             |                 |
             +--------+--------+
                      |
                      v
               IMessageConvert
                  (Interface)
                      |
                  convert()
```

### 3.1 IMessageConvert.java

```java
interface IMessageConvert {

    String convert(String file);

}
```

**Explanation:**

The interface defines a contract. Any class implementing `IMessageConvert` must provide an implementation of `convert()`.

### 3.2 MyApplication.java

```java
import java.util.Scanner;

public class MyApplication {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // UI Layer
        System.out.println("Enter file: ");
        String file = sc.nextLine();

        System.out.println("Enter file extension (pdf, word): ");
        String type = sc.nextLine();

        MessageConverter m = new MessageConverter();
        String result = m.convertMessage(file, type);

        if (result != null) {
            System.out.println("Successfully converted...!!");
            System.out.println(result);
        } else {
            System.out.println("Not converted...!! Try again.");
        }

        sc.close();
    }
}
```

### 3.3 MessageConverter.java

```java
public class MessageConverter {

    public String convertMessage(String file, String type) {

        IMessageConvert obj = MessageFactory.getObj(type);

        if (obj == null) {
            return null;
        }

        return obj.convert(file);
    }
}
```

### 3.4 MessageFactory.java

```java
public class MessageFactory {

    public static IMessageConvert getObj(String type) {

        IMessageConvert convertObj;

        if (type.equalsIgnoreCase("pdf")) {

            convertObj = new PdfConverter();

        } else if (type.equalsIgnoreCase("word")) {

            convertObj = new WordConverter();

        } else {

            convertObj = null;

        }

        return convertObj;
    }
}
```

### 3.5 PdfConverter.java

```java
public class PdfConverter implements IMessageConvert {

    @Override
    public String convert(String file) {

        return "<pdf> " + file + " </pdf>";

    }
}
```

### 3.6 WordConverter.java

```java
public class WordConverter implements IMessageConvert {

    @Override
    public String convert(String file) {

        return "<word> " + file + " </word>";

    }
}
```

### Advantages

1. `MessageConverter` depends on an interface rather than a concrete implementation.
2. Different converter classes can implement the same contract.
3. Interfaces support flexible implementation and multiple inheritance of type.
4. The application can work with different implementations through runtime polymorphism.
5. Composition allows an object to use another object through dependency injection.

### Current Limitation

The factory still contains conditional statements and directly creates concrete objects.

Therefore, adding a new converter still requires modifying `MessageFactory`.

**Technical observation:**

Using an interface improves abstraction and flexibility, but an interface alone does not guarantee complete loose coupling or OCP compliance.

---

# 4. Important Concept – If Abstract Class Already Provides Abstraction, Why Do We Need an Interface?

This is an important question in Java architecture.

Both abstract classes and interfaces provide abstraction, but they solve slightly different design requirements.

### Abstract Class vs Interface

| Abstract Class | Interface |
|---|---|
| Provides partial abstraction | Defines a contract |
| Supports instance variables | Fields are implicitly public, static and final |
| Supports constructors | Cannot have constructors |
| Supports abstract and concrete methods | Supports abstract methods, default methods, static methods and private methods |
| A class can extend only one class | A class can implement multiple interfaces |
| Useful for shared state and common implementation | Useful for defining capabilities and common behavior |

### Why prefer an interface in this project?

Imagine we introduce three converters:

- `PdfConverter`
- `WordConverter`
- `ExcelConverter`

All three must perform a conversion operation.

We don't necessarily need a common parent class with shared state or implementation.

We only need a common contract:

```java
interface IMessageConvert {

    String convert(String file);

}
```

Now every converter can independently implement this contract.

```java
class PdfConverter implements IMessageConvert {
    public String convert(String file) {
        return "<pdf>" + file + "</pdf>";
    }
}
```

```java
class WordConverter implements IMessageConvert {
    public String convert(String file) {
        return "<word>" + file + "</word>";
    }
}
```

**The key difference:**

- Abstract class: Use it when related classes need a common base, shared state, or reusable implementation.
- Interface: Use it when different classes need to follow a common contract without being forced into the same class hierarchy.

Remember: An abstract class also achieves abstraction. An interface is not mandatory for loose coupling; it is often a more flexible choice when you only need a contract.

---

# 5. Understanding the Important OOP & Design Principles

| Concept | Technical Explanation |
|---|---|
| Tight Coupling | A class directly depends on specific concrete implementations. |
| Abstraction | Hides implementation details and exposes essential functionality. |
| Abstract Class | Provides a common base with shared state, concrete methods, and abstract methods. |
| Interface | Defines a contract that implementing classes must follow. |
| Polymorphism | Allows one reference type to represent multiple implementation types. |
| Composition | Builds functionality by combining objects and delegating responsibilities. |
| Loose Coupling | Minimizes direct dependencies between software components. |
| OCP (Open/Closed Principle) | Software entities should be open for extension but closed for modification. |

### Understanding OCP with an Example

**Without OCP:**

Every time we introduce a new converter, we modify the existing factory.

```java
if (type.equalsIgnoreCase("pdf")) {
    // Create PDF converter
} else if (type.equalsIgnoreCase("word")) {
    // Create Word converter
} else if (type.equalsIgnoreCase("excel")) {
    // Create Excel converter
}
```

**With an extensible design:**

We can register implementations in a registry or use dependency injection.

The application can then select a converter without adding another conditional statement.

---

# 6. Final Architecture Comparison

| Feature | Approach 1 | Approach 2 | Approach 3 |
|---|---|---|---|
| Abstraction | No | Yes | Yes |
| Inheritance | No | Yes | No |
| Interface | No | No | Yes |
| Polymorphism | No | Yes | Yes |
| Factory Pattern | No | Yes | Yes |
| Concrete dependency in MessageConverter | Yes | No | No |
| Factory knows concrete classes | Yes | Yes | Yes |
| Extensible without modifying factory | No | No | No |

## 🚀 Future Enhancements

- Explore Dependency Injection.
- Implement Factory and Strategy Design Patterns.
- Integrate actual PDF processing libraries.
- Develop a GUI or web-based application.

## 🎓 Learning Outcome

This project demonstrates the evolution of software architecture through Core Java concepts.

The objective is not just to make the application work, but to understand how to design software that is maintainable, flexible, extensible, and easier to test.

**Core Design Principle:**

> Program to an interface, not an implementation.


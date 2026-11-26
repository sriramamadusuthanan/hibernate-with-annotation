# Hibernate with Annotations: Quick Revision Notes

A small project using **Hibernate (ORM) + MySQL + annotations** to save and fetch `Student` data.

---

## 1. What is Hibernate?

- **ORM (Object Relational Mapping)** tool: maps Java classes to database tables, objects to rows, and fields to columns.
- You work with objects; Hibernate generates the SQL.
- Sits on top of JDBC.

| Java | Database |
|---|---|
| Class (`Student`) | Table (`stdinfo`) |
| Object | Row |
| Field (`name`) | Column (`name_of_Student`) |

---

## 2. Project Structure

```
src/
 └── java_cls/
      ├── Student.java          (entity class)
      ├── MainConnection.java   (insert)
      ├── FetchAll.java         (read)
      ├── UpdateStudent.java    (update)
      └── DeleteStudent.java    (delete)
hib.cfg.xml                     (Hibernate config)
```

---

## 3. Config File (`hib.cfg.xml`)

Holds the DB connection details and the entity mapping.

```xml
<hibernate-configuration>
    <session-factory>
        <property name="connection.driver_class">com.mysql.cj.jdbc.Driver</property>
        <property name="connection.url">jdbc:mysql://127.0.0.1:3306/student</property>
        <property name="connection.username">root</property>
        <property name="connection.password">root</property>

        <property name="show_sql">true</property>
        <property name="hbm2ddl.auto">update</property>

        <mapping class="java_cls.Student"/>
    </session-factory>
</hibernate-configuration>
```

**Key points**
- `show_sql=true`: prints generated SQL in the console.
- `hbm2ddl.auto` values:
  - `update`: creates the table if missing and adds new columns. Keeps data.
  - `create`: drops and recreates tables on every start (data lost).
  - `create-drop`: like create, and drops on shutdown.
  - `validate`: only checks that the schema matches.
- `<mapping class="..."/>` needs the **full package name + class name** and must match the real package exactly.
- Correct DOCTYPE:
  ```xml
  <!DOCTYPE hibernate-configuration PUBLIC
      "-//Hibernate/Hibernate Configuration DTD 3.0//EN"
      "http://www.hibernate.org/dtd/hibernate-configuration-3.0.dtd">
  ```

---

## 4. Entity Class (`Student.java`)

```java
@Entity
@Table(name = "stdinfo")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name_of_Student")
    private String name;

    // getters and setters
}
```

| Annotation | Meaning |
|---|---|
| `@Entity` | This class is mapped to a table |
| `@Table(name="...")` | Table name (default is the class name) |
| `@Id` | Primary key |
| `@GeneratedValue` | Id is generated automatically |
| `@Column(name="...")` | Column name (default is the field name) |

**Rules for an entity**
- Needs a **no-arg constructor** (the default one is fine if you write none).
- Needs an `@Id` field.
- Use getters and setters.
- Use `GenerationType.IDENTITY` for MySQL auto-increment. Don't call `setId()` when the id is generated.

---

## 5. Core Hibernate Objects

| Object | Role | Created |
|---|---|---|
| `Configuration` | Reads the cfg file | Once |
| `SessionFactory` | Heavy, thread-safe, builds sessions | Once per app |
| `Session` | Light, one unit of work, not thread-safe | Per operation |
| `Transaction` | Groups changes; commit or rollback | For insert, update, delete |

### Standard setup (needed in every `main`)

```java
Configuration cfg = new Configuration();
cfg.configure("hib.cfg.xml");            // name of YOUR cfg file

SessionFactory sf = cfg.buildSessionFactory();
Session se = sf.openSession();

// ... do work ...

se.close();
sf.close();
```

---

## 6. CRUD Operations

### Insert (Create)
```java
Transaction tx = se.beginTransaction();
Student s = new Student();
s.setName("Sriram");
se.save(s);
tx.commit();
```

### Read one row by id
```java
Student s = se.get(Student.class, 1);   // null if not found
```
- `get()`: hits the DB immediately and returns `null` if missing.
- `load()`: returns a lazy proxy and throws `ObjectNotFoundException` if missing.

### Read all rows (HQL)
```java
List<Student> list = se.createQuery("from Student", Student.class).list();
for (Student s : list) {
    System.out.println(s.getId() + " - " + s.getName());
}
```

### Read with a condition
```java
Query<Student> q = se.createQuery("from Student where name = :n", Student.class);
q.setParameter("n", "Sriram");
List<Student> result = q.list();
```

### Update
```java
Transaction tx = se.beginTransaction();
Student s = se.get(Student.class, 1);   // load first
if (s != null) {
    s.setName("New Name");
    se.update(s);      // optional, the loaded object is already tracked
    tx.commit();
} else {
    tx.rollback();
}
```

### Delete
```java
Transaction tx = se.beginTransaction();
Student s = se.get(Student.class, 1);
if (s != null) {
    se.delete(s);      // delete(null) throws an exception
    tx.commit();
} else {
    tx.rollback();
}
```

### Update / delete with HQL (no need to load the object)
```java
Transaction tx = se.beginTransaction();

int updated = se.createQuery("update Student set name = :n where id = :i")
        .setParameter("n", "New Name")
        .setParameter("i", 1)
        .executeUpdate();

int deleted = se.createQuery("delete from Student where id = :i")
        .setParameter("i", 2)
        .executeUpdate();

tx.commit();
```
- `executeUpdate()` returns an **int**: the number of rows affected (`0` means no row matched, not an error).
- Only for `update` and `delete` queries. Use `list()` or `uniqueResult()` for `from` queries.
- Must run inside a transaction.

### Never update the primary key
```java
Student s = se.get(Student.class, 1);
s.setId(5);        // error: identifier of an instance was altered from 1 to 5
```
Hibernate uses the id as the object's identity, so it can't be changed. Update other fields, or delete the row and save a new one.

> **Reads don't need a transaction. Insert, update and delete do.**

---

## 7. HQL (Hibernate Query Language)

- Written against **class and field names**, not table and column names.
- `from Student` (not `from stdinfo`)
- `where name = :n` (not `name_of_Student`)
- `:n` is a named parameter, set with `q.setParameter("n", value)`. It prevents SQL injection.

### Query result methods

`q` is the **Query object**, not a list.

| Method | Returns | Use when |
|---|---|---|
| `q.list()` | `List<T>` (empty, one or many) | 0 or more rows |
| `q.uniqueResult()` | one object or `null` | at most 1 row (throws if more than 1) |
| `q.getSingleResult()` | one object | exactly 1 row (throws if none) |

Search by a unique field (id): `get()` or `uniqueResult()`.
Search by a field that can repeat (name): `list()`.

---

## 8. Transactions and Rollback

A transaction groups operations so that **all succeed or none do**.

| | What happens |
|---|---|
| `tx.commit()` | Makes all changes permanent |
| `tx.rollback()` | Cancels all changes since `beginTransaction()` |

- Bank example: take 500 from A, add 500 to B. If the second step fails, rollback undoes the first so data stays consistent.
- After `commit()` or `rollback()` the transaction is finished. You can't roll back after a successful commit.
- This is the **A** (Atomicity) in **ACID**: Atomicity, Consistency, Isolation, Durability (a common interview question).

### Standard safe pattern
```java
Transaction tx = null;
try {
    tx = se.beginTransaction();

    Student s = new Student();
    s.setName("Sriram");
    se.save(s);

    tx.commit();
} catch (Exception e) {
    if (tx != null) {
        tx.rollback();     // undo if anything went wrong
    }
    e.printStackTrace();
} finally {
    se.close();
}
```

---

## 9. Common Errors and Fixes

| Error | Cause | Fix |
|---|---|---|
| `ClassNotFoundException: java.cls.Student` | Mapping name doesn't match the real package | Use the exact package, e.g. `java_cls.Student` |
| `Prohibited package name: java...` | Package starts with `java.` | Never use `java.*` as a package name |
| `Could not locate cfg.xml` | Wrong file name or location | Match the name in `configure("...")` and keep the file at the root of `src` |
| `Table doesn't exist` | Wrong `hbm2ddl.auto` or table name | Use `update`, check `@Table` |
| `hibernate_sequence doesn't exist` | Default id strategy on MySQL | Use `GenerationType.IDENTITY` |
| `Communications link failure` | MySQL not running or wrong URL or port | Start MySQL, check the URL |
| `NonUniqueResultException` | `uniqueResult()` matched more than 1 row | Use `list()` |
| `identifier of an instance was altered` | Called `setId()` on a loaded object | Never change the primary key |
| `StaleStateException ... row count: 0` | Updating or deleting a row that doesn't exist | `get()` first and check for `null` |
| Code runs but DB doesn't change | Forgot `tx.commit()` | Commit after insert, update, delete |

---

## 10. Git Cheat Sheet

```bash
git clone <url>                  # download a repo
git status                       # see what changed
git add .                        # stage all changes
git commit -m "message"          # save a snapshot locally
git push                         # upload to GitHub
git pull                         # download new changes
git log --oneline                # commit history
```

**Eclipse:** File → Import → Git → Projects from Git (clone), and Team → Commit / Push (save).

**Push login:** use a GitHub **personal access token**, not your password.

**`.gitignore` used**
```
*.class
bin/
out/
target/
.idea/
*.iml
.classpath
.project
.settings/
*.log
.DS_Store
Thumbs.db
```

Not pushed: compiled files and IDE settings. Pushed: source code, config, `pom.xml`, and `lib/` jars (unless ignored).

---

## 11. Setup Checklist for a New Machine

1. Install JDK, Eclipse and MySQL.
2. Clone the repo.
3. Re-add the jars (Hibernate, MySQL connector) via Build Path if it isn't a Maven project. For Maven, use Maven → Update Project.
4. Create the `student` database in MySQL: `CREATE DATABASE student;`
5. Check the username and password in the cfg file.
6. Run `MainConnection` (insert), then `FetchAll` (read).

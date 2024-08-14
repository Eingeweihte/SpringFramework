# Spring Framework #2.7 - Students list

Simple CLI students list written via
[Spring Boot](https://spring.io/projects/spring-boot) & [Spring Shell](https://spring.io/projects/spring-shell).
ASCII-tables provided by [ASCII Table](https://github.com/vdmeer/asciitable). Uses OpenJDK version 21.


## Building

### Powershell
```powershell
.\gradlew.bat build
cd .\build\artifacts
```


## Running

### Powershell

Switch code page to UTF-8 (if requires):
```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::GetEncoding("utf-8")
```
ASCII-tables can have incorrect rendering without this.

Run application directly:
```powershell
java -jar .\students-list-${version}-SNAPSHOT.jar
```


## Deploying

### Docker

Build image:
```shell
docker build -t students-list .
```

Run temp container:
```shell
docker run --name students-list --rm -it students-list
```

Or create container and then start this:
```shell
docker create -it --name students-list students-list
docker start -i students-list
```

You can get terminal bash-session like this:
```shell
docker exec -it students-list bash
```


## Usage

### Commands
Default `help` page looks like this:
```text
Student list commands:
    add-student, as     : Adds new student to list
    print-students, psl : Prints students list
    print-student, ps   : Prints student info by id
    update-student, us  : Updates student info by id
    delete-student, ds  : Deletes student by id
    drop-students, dsl  : Drops students list. All records will be permanently removed
    save, s             : Saves students list to file
```
You can use `-h` key to see help page regarding each command.

#### Arguments

- `add-student`, `as`:
  - `add-student --first-name <fname> --last-name <lname> --age <age>`
  - `as -f <fname> -l <lname> -a <age>`
  - `as <fname> <lname> <age>`
<br/><br/>
- `print-students`, `psl`:
  - no args
<br/><br/>
- `print-student`, `ps`:
  - `print-student --id <id>`
  - `ps -i <id>`
  - `ps <id>`
<br/><br/>
- `update-student`, `us`:
  - `<id>` arg is mandatory, the others are not
  - `update-student --id <id> [--first-name <fname>] [--last-name <lname>] [--age <age>]`
  - `us -i <id> [-f <fname>] [-l <lname>] [-a <age>]`
  - `us <id> [<fname>] [<lname>] [<age>]`
<br/><br/>
- `delete-student`, `ds`:
  - `delete-student --id <id>`
  - `ds -i <id>`
  - `ds <id>`
<br/><br/>
- `drop-students`, `dsl`:
  - no args
  - this command want to clarify you intentions:
    - `YES`, `yes`, `Y`, `y` for affirmation
    - `NO`, `no`, `N`, `n`, `<empty_string>` for disavowal (default value)
    - all leading and trailing white space will be ignored
<br/><br/>
- `save`, `s`:
  - `<file_path>` arg is optional. If `<file_path>` not specified will be selected default path - `./students.data`
  - `save [--path <file_path>]`
  - `s [-p <file_path>]`
  - `s [<file_path>]`
  - if file by `<file_path>` is existed, it will be overwritten

Whatever `<age>` must be positive value.

## Configure

Default `application.yml` looks like this:
```yml
spring:
  application:
    name: Students list
  profiles:
    active:
      - file-logging
  shell:
    interactive:
      enabled: true
    script:
      enabled: true
    command:
      version:
        enabled: false
    config:
      location: ./logs
    history:
      name: commands-history.log

app:
  load-default-students:
    active: true
    filepath: ./students.data

```
where:
- `app.load-default-students.active` - is the flag in charge of loading default students list,
`app.load-default-students.filepath` - filepath to storage file;
- `spring.shell.config.location` - filepath to shell commands history file,
`spring.shell.history.name` - name of this file;
- `spring.profiles.active`:
    - `console-logging` - in charge of enable console log appending;
    - `file-logging` - in charge of enable file log appending. Log files can be found in `./logs` directory.


## In addition
In `./build/artifacts` directory, after building project, you can found demonstrative
spring-shell-script (`.sss`) file which charge of creating 20 students, then save them to file by default path.
This script can be executed via built-in `script` command.

Also, in the same place you can found saved students list (`.data`) file
which was generated via `save` command.
This `.data` file represents itself
[Serialized Java Data](https://docs.oracle.com/en/java/javase/21/docs/specs/serialization/)
which contains `HashMap<UUID, Student>`. `Student` class implementation can be found
**[here](src/main/java/der/eingeweihte/studentslist/data/Student.java)**.

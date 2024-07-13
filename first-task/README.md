# Spring Framework #1.8 - CLI Contacts list

Simple CLI contacts list written via
[spring-context](https://mvnrepository.com/artifact/org.springframework/spring-context)
& [jakarta.annotation-api](https://mvnrepository.com/artifact/jakarta.annotation/jakarta.annotation-api).
Uses OpenJDK version 21.

## Building

### Powershell:
```powershell
.\gradlew.bat shadowJar
cd .\build\libs\
```

## Usage

### Run
```powershell
java -jar .\Contacts-list.jar
```

### Commands

Lowercase is admissible.
```
ADD <name>; <phone_number>; <email_address> - add new contact
LIST                                        - print all contacts
DELETE <email_address>                      - delete contact
SAVE                                        - save all contacts to file
EXIT                                        - close the application
```
- `ADD` command allows any order of properties.
- `SAVE` command creates (by default) `.\output\contacts.txt` file that contains contacts list. 
Path to output file can be specified by `application.properties` file.

## Configure

### Default `application.properties` looks like this:
```properties
app.default-contacts-path=default-contacts.txt
app.file-for-save=output/contacts.txt

# default, init
spring.profiles.active=default, init
```
where:
- `app.default-contacts-path` - classpath to default contacts list. Default contacts list will be loaded
if `spring.profiles.active` contains `init` profile.
- `app.file-for-save` - local path to contacts list where those will be saved after executing `SAVE` command.
- `spring.profiles.active` - list of spring active profiles.

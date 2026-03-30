JelszoOr - Readme

1) Projekt rovid leiras
A JelszoOr (Jelszo Biztonsagi Elemzo Rendszer) egy Spring Boot + HTML/CSS/JS alapu webes alkalmazas,
amely jelszoerosseget elemez, brute force szimulaciot vegez, jelszogeneratort es oktato tippeket ad.

2) Importalas (IntelliJ IDEA)
- File -> Open -> valaszd a projekt gyoker mappajat: C:\Users\ASUS\Desktop\szakvizsga
- Az IntelliJ automatikusan felismeri a Maven projektet (pom.xml).

3) Szükséges eszkozok / verziok
- Java: 23.0.1 (a projekt ezen a verzion futott)
- Spring Boot: 3.1.5
- Build eszkoz: Maven
- Fejlesztoeszkoz: IntelliJ IDEA

4) Futtatas
- Parancssorbol:
  mvn spring-boot:run
- Vagy IntelliJ-ben: Run -> PasswordSecurityGameApplication

5) Eles
- Bongeszo: http://localhost:8080/
- H2 konzol (opcionalis): http://localhost:8080/h2-console
  JDBC URL: jdbc:h2:mem:passworddb
  User: sa
  Password: (ures)

6) Adatperzisztencia
A projekt H2 in-memory adatbazist hasznal (nincs tavoli perzisztencia). Emiatt kulon script a tavoli
szerver helyi kivaltasara nem szukseges.

7) Kezdeti beallitas
Nincs kulon beallitas. A rendszer inditaskor automatikusan betolti a mintadatokat (tippek es gyakori
jelszavak) a data.sql-bol.


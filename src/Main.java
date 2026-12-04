import models.Contact;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    Scanner scanner = new Scanner(System.in);
    ArrayList<Contact> contacts = new ArrayList<>();
    final Path CONTACT_FILE = Path.of("kontakter.txt");
    boolean running = true;

    void main() {
        if (!loadContacts()) {
            IO.println("Programmet avslutas för att skydda den sparade filen.");
            return;
        }

        while (running) {
            showMenu();
            int choice = readNumber("Val: ");

            switch (choice) {
                case 1 -> addContact();
                case 2 -> showContacts();
                case 3 -> showContact();
                case 4 -> editContact();
                case 5 -> deleteContact();
                case 0 -> stop();
                default -> IO.println("Okänt menyval. Välj ett nummer från 0 till 5.");
            }

            if (running) {
                IO.print("Tryck Enter för att fortsätta...");
                scanner.nextLine();
            }
        }
        scanner.close();
    }

    void showMenu() {
        IO.println("\n=== Kontaktboken ===");
        IO.println("1. Lägg till kontakt");
        IO.println("2. Visa alla kontakter");
        IO.println("3. Visa en kontakt");
        IO.println("4. Ändra kontakt");
        IO.println("5. Ta bort kontakt");
        IO.println("0. Avsluta");
    }

    String readText(String question) {
        IO.print(question);
        return scanner.nextLine();
    }

    int readNumber(String question) {
        // Hela raden läses så att även en tom rad kan hanteras.
        String input = readText(question).trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    String readName() {
        String name = readText("Namn: ").trim();
        while (name.isBlank()) {
            name = readText("Namnet får inte vara tomt. Skriv ett namn: ").trim();
        }
        return name;
    }

    Contact readContact() {
        String name = readName();
        String email = readText("E-post: ").trim();
        String phone = readText("Telefon: ").trim();
        return new Contact(name, email, phone);
    }

    void addContact() {
        Contact contact = readContact();
        contacts.add(contact);
        IO.println("Kontakten har lagts till.");
        saveContacts();
    }

    void showContacts() {
        if (contacts.isEmpty()) {
            IO.println("Det finns inga kontakter ännu.");
            return;
        }

        for (int i = 0; i < contacts.size(); i++) {
            Contact contact = contacts.get(i);
            IO.println((i + 1) + ". " + contact.getName());
            IO.println("   E-post: " + contact.getEmail());
            IO.println("   Telefon: " + contact.getPhone());
        }
    }

    int selectContact() {
        showContacts();
        if (contacts.isEmpty()) {
            return -1;
        }

        int number = readNumber("Kontaktens nummer: ");
        if (number < 1 || number > contacts.size()) {
            IO.println("Det finns ingen kontakt med det numret.");
            return -1;
        }
        return number - 1;
    }

    void showContact() {
        int index = selectContact();
        if (index == -1) {
            return;
        }

        Contact contact = contacts.get(index);
        IO.println("=== Kontaktuppgifter ===");
        IO.println("Namn: " + contact.getName());
        IO.println("E-post: " + contact.getEmail());
        IO.println("Telefon: " + contact.getPhone());
    }

    void editContact() {
        int index = selectContact();
        if (index == -1) {
            return;
        }

        IO.println("Skriv kontaktens nya uppgifter.");
        String name = readName();
        String email = readText("E-post: ").trim();
        String phone = readText("Telefon: ").trim();

        Contact contact = contacts.get(index);
        contact.setName(name);
        contact.setEmail(email);
        contact.setPhone(phone);
        IO.println("Kontakten har ändrats.");
        saveContacts();
    }

    void deleteContact() {
        int index = selectContact();
        if (index == -1) {
            return;
        }

        Contact contact = contacts.remove(index);
        IO.println(contact.getName() + " har tagits bort.");
        saveContacts();
    }

    boolean loadContacts() {
        try (BufferedReader reader = Files.newBufferedReader(
                CONTACT_FILE, StandardCharsets.UTF_8)) {
            String name = reader.readLine();
            while (name != null) {
                String email = reader.readLine();
                String phone = reader.readLine();

                if (name.isBlank() || email == null || phone == null) {
                    IO.println("Kontaktfilen är icke fullständig eller innehåller ett tomt namn.");
                    return false;
                }

                contacts.add(new Contact(name, email, phone));
                name = reader.readLine();
            }
            return true;
        } catch (NoSuchFileException e) {
            IO.println("Ingen kontaktfil finns ännu. Du börjar med en tom lista.");
            return true;
        } catch (IOException e) {
            IO.println("Kontaktfilen kunde inte läsas: " + e.getMessage());
            return false;
        }
    }

    boolean saveContacts() {
        Path temporaryFile = Path.of("kontakter.tmp");
        try {
            // Skriv klart den nya filen innan den gamla ersätts.
            try (BufferedWriter writer = Files.newBufferedWriter(
                    temporaryFile, StandardCharsets.UTF_8)) {
                for (int i = 0; i < contacts.size(); i++) {
                    Contact contact = contacts.get(i);
                    writer.write(contact.getName());
                    writer.newLine();
                    writer.write(contact.getEmail());
                    writer.newLine();
                    writer.write(contact.getPhone());
                    writer.newLine();
                }
            }

            Files.move(temporaryFile, CONTACT_FILE,
                    StandardCopyOption.REPLACE_EXISTING);
            IO.println("Kontakterna har sparats.");
            return true;
        } catch (IOException e) {
            IO.println("Kontakterna kunde inte sparas: " + e.getMessage());
            IO.println("Ändringarna finns bara i minnet. Försök spara igen genom att välja 0.");
            return false;
        }
    }

    void stop() {
        if (saveContacts()) {
            running = false;
            IO.println("Kontaktboken avslutas.");
        } else {
            IO.println("Programmet är kvar i menyn så att du kan försöka igen.");
        }
    }
}

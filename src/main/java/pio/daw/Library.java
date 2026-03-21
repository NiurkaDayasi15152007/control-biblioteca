package pio.daw;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Library implements Controlable {

    private Map<String, User> users;

    public static Library fromFile(Path path) {
        Library library = new Library();
        try (BufferedReader br = new BufferedReader(new FileReader(path.toFile()))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length != 2) {
                    continue;
                }
                String id = parts[0].trim();
                String evento = parts[1].trim();
                EventType e = evento.equals("ENTRADA") ? EventType.ENTRY : EventType.EXIT;
                library.registerChange(id, e);
            }
        } catch (IOException ex) {
            System.err.println("Error al leer el fichero: " + ex.getMessage());
            System.exit(1);
        }
        return library;
    }

    private Library() {
        this.users = new HashMap<>();
    }

    @Override
    public void registerChange(String id, EventType e) {
        users.putIfAbsent(id, new User(id));
        users.get(id).registerChange(e);
    }

    @Override
    public List<User> getCurrentInside() {
        List<User> inside = new ArrayList<>();
        for (User u : users.values()) {
            if (u.isInside()) {
                inside.add(u);
            }
        }
        inside.sort((a, b) -> a.getId().compareTo(b.getId()));
        return inside;
    }

    @Override
    public List<User> getMaxEntryUsers() {
        if (users.isEmpty()) {
            return Collections.emptyList();
        }
        int max = 0;
        for (User u : users.values()) {
            if (u.getEntryCount() > max) {
                max = u.getEntryCount();
            }
        }
        List<User> result = new ArrayList<>();
        for (User u : users.values()) {
            if (u.getEntryCount() == max) {
                result.add(u);
            }
        }
        result.sort((a, b) -> a.getId().compareTo(b.getId()));
        return result;
    }

    @Override
    public List<User> getUserList() {
        List<User> list = new ArrayList<>();
        for (User u : users.values()) {
            if (u.getEntryCount() > 0) {
                list.add(u);
            }
        }
        list.sort((a, b) -> a.getId().compareTo(b.getId()));
        return list;
    }

    @Override
    public void printResume() {
        System.out.println("Usuarios actualmente dentro de la biblioteca:");
        for (User u : getCurrentInside()) {
            System.out.println(u.getId());
        }
        System.out.println();
        System.out.println("Número de entradas por usuario:");
        for (User u : getUserList()) {
            System.out.println(u.getId() + " -> " + u.getEntryCount());
        }
        System.out.println();
        System.out.println("Usuario(s) con más entradas:");
        for (User u : getMaxEntryUsers()) {
            System.out.println(u.getId());
        }
    }
}

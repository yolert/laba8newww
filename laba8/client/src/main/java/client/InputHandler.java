package client;

import common.commands.CommandRequest;
import common.model.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;

public class InputHandler {

    private static final java.util.Set<String> COMMANDS_WITH_PAYLOAD = java.util.Set.of(
            "insert", "update", "replace_if_greater", "replace_if_lower", "remove_greater"
    );

    public static CommandRequest buildCommandRequest(String inputLine, BufferedReader br,
                                                     String login, String password,
                                                     boolean interactive) throws IOException {
        if (inputLine == null || inputLine.trim().isEmpty()) return null;

        String[] tokens = inputLine.trim().split("\\s+");
        String commandName = tokens[0].toLowerCase();

        if (COMMANDS_WITH_PAYLOAD.contains(commandName)) {
            if (interactive) System.out.println("--- Ввод данных для команды: " + commandName + " ---");
            StudyGroup payload = readStudyGroup(commandName, tokens, br, interactive);
            return new CommandRequest(commandName, tokens, payload, login, password);
        }

        return new CommandRequest(commandName, tokens, null, login, password);
    }

    private static StudyGroup readStudyGroup(String commandName, String[] tokens,
                                             BufferedReader br, boolean interactive)
            throws IOException {
        long id = -1;
        if (commandName.equals("update") ||
                commandName.equals("replace_if_greater") ||
                commandName.equals("replace_if_lower")) {
            if (tokens.length >= 3) {
                try { id = Long.parseLong(tokens[2]); }
                catch (NumberFormatException e) { id = readLong("ID элемента", 1, Long.MAX_VALUE, br, interactive); }
            } else {
                id = readLong("ID элемента", 1, Long.MAX_VALUE, br, interactive);
            }
        }

        String name = readNonEmptyString("Введите название группы", br, interactive);
        long cx    = readLong("Введите координату X", Long.MIN_VALUE, Long.MAX_VALUE, br, interactive);
        double cy  = readDouble("Введите координату Y (макс 860)", -Double.MAX_VALUE, 860.0, br, interactive);
        Coordinates coordinates = new Coordinates(cx, cy);

        int studentsCount    = readInt("Введите количество студентов", 1, Integer.MAX_VALUE, br, interactive);
        long shouldBeExpelled = readLong("Введите количество к отчислению", 1, Long.MAX_VALUE, br, interactive);

        if (interactive) System.out.println("Форма обучения " + Arrays.toString(FormOfEducation.values()) + " (или пусто):");
        FormOfEducation foe = readEnumOrNull(FormOfEducation.class, br);

        if (interactive) System.out.println("Семестр " + Arrays.toString(Semester.values()) + ":");
        Semester semester = readEnum(Semester.class, br, interactive);

        Person admin = readPersonOptional(br, interactive);

        return new StudyGroup(id, name, coordinates, null,
                studentsCount, shouldBeExpelled, foe, semester, admin);
    }

    private static Person readPersonOptional(BufferedReader br, boolean interactive) throws IOException {
        if (interactive) System.out.print("Создать администратора? (да/нет): ");
        String answer = br.readLine();
        if (answer == null) return null;
        answer = answer.trim().toLowerCase();
        if (!answer.startsWith("д") && !answer.startsWith("y")) return null;

        String name   = readNonEmptyString("Введите имя администратора", br, interactive);
        long weight   = readLong("Введите вес (кг)", 1, Long.MAX_VALUE, br, interactive);
        if (interactive) System.out.println("Гражданство " + Arrays.toString(Country.values()) + " (или пусто):");
        Country nat   = readEnumOrNull(Country.class, br);
        return new Person(name, weight, nat);
    }


    private static String readNonEmptyString(String prompt, BufferedReader br, boolean interactive)
            throws IOException {
        while (true) {
            if (interactive) System.out.print(prompt + ": ");
            String s = br.readLine();
            if (s == null) throw new IOException("Поток закрыт");
            s = s.trim();
            if (!s.isEmpty()) return s;
            if (interactive) System.out.println("Поле не может быть пустым!");
        }
    }

    private static long readLong(String prompt, long min, long max, BufferedReader br, boolean interactive)
            throws IOException {
        while (true) {
            if (interactive) System.out.print(prompt + " (" + min + ".." + max + "): ");
            String s = br.readLine();
            if (s == null) throw new IOException("Поток закрыт");
            try {
                long v = Long.parseLong(s.trim());
                if (v >= min && v <= max) return v;
                if (interactive) System.out.println("Значение вне диапазона!");
            } catch (NumberFormatException e) {
                if (interactive) System.out.println("Ожидается целое число!");
            }
        }
    }

    private static int readInt(String prompt, int min, int max, BufferedReader br, boolean interactive)
            throws IOException {
        while (true) {
            if (interactive) System.out.print(prompt + " (" + min + ".." + max + "): ");
            String s = br.readLine();
            if (s == null) throw new IOException("Поток закрыт");
            try {
                int v = Integer.parseInt(s.trim());
                if (v >= min && v <= max) return v;
                if (interactive) System.out.println("Значение вне диапазона!");
            } catch (NumberFormatException e) {
                if (interactive) System.out.println("Ожидается целое число!");
            }
        }
    }

    private static double readDouble(String prompt, double min, double max, BufferedReader br, boolean interactive)
            throws IOException {
        while (true) {
            if (interactive) System.out.print(prompt + ": ");
            String s = br.readLine();
            if (s == null) throw new IOException("Поток закрыт");
            try {
                double v = Double.parseDouble(s.trim());
                if (v >= min && v <= max) return v;
                if (interactive) System.out.println("Значение вне диапазона!");
            } catch (NumberFormatException e) {
                if (interactive) System.out.println("Ожидается число!");
            }
        }
    }

    private static <T extends Enum<T>> T readEnum(Class<T> cls, BufferedReader br, boolean interactive)
            throws IOException {
        while (true) {
            String s = br.readLine();
            if (s == null) throw new IOException("Поток закрыт");
            try { return Enum.valueOf(cls, s.trim().toUpperCase()); }
            catch (IllegalArgumentException e) {
                if (interactive) System.out.println("Недопустимое значение! Варианты: " + Arrays.toString(cls.getEnumConstants()));
            }
        }
    }

    private static <T extends Enum<T>> T readEnumOrNull(Class<T> cls, BufferedReader br)
            throws IOException {
        String s = br.readLine();
        if (s == null || s.trim().isEmpty()) return null;
        try { return Enum.valueOf(cls, s.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { return null; }
    }
}

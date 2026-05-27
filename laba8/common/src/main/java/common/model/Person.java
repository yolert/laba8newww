package common.model;

import java.util.Objects;

/**
 * Класс для представления персоны (администратора учебной группы).
 * Используется в классе {@link StudyGroup} как поле {@code groupAdmin}.
 *
 * <p>Поля класса:</p>
 * <ul>
 *   <li>{@code name} — имя персоны (не может быть null, строка не может быть пустой)</li>
 *   <li>{@code weight} — вес персоны в кг (значение должно быть больше 0)</li>
 *   <li>{@code nationality} — гражданство персоны (может быть null)</li>
 * </ul>
 *
 * @see StudyGroup
 * @see Country
 */
public class Person {
    /**
     * Имя персоны.
     * Поле не может быть null.
     * Строка не может быть пустой (после trim()).
     */
    private String name;

    /**
     * Вес персоны в килограммах.
     * Значение поля должно быть больше 0.
     * Используется тип long для поддержки очень больших значений.
     */
    private long weight;

    /**
     * Гражданство персоны.
     * Поле может быть null (персона может не указывать гражданство).
     * Тип — перечисление {@link Country}.
     *
     * @see Country
     */
    private Country nationality;

    /**
     * Конструктор класса Person.
     *
     * @param name имя персоны (не может быть null или пустой строкой)
     * @param weight вес персоны в кг (должен быть > 0)
     * @param nationality гражданство персоны (может быть null)
     * @throws IllegalArgumentException если имя null/пустое или вес <= 0
     */
    public Person(String name, long weight, Country nationality) {
        if (name == null) {
            throw new IllegalArgumentException("Имя персоны не может быть null");
        }
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя персоны не может быть пустой строкой");
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("Вес персоны должен быть больше 0");
        }
        this.name = name.trim();
        this.weight = weight;
        this.nationality = nationality;
    }

    /**
     * Возвращает имя персоны.
     *
     * @return имя персоны
     */
    public String getName() {
        return name;
    }

    /**
     * Устанавливает имя персоны.
     *
     * @param name новое имя персоны (не может быть null или пустой строкой)
     * @throws IllegalArgumentException если имя null/пустое
     */
    public void setName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Имя персоны не может быть null");
        }
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя персоны не может быть пустой строкой");
        }
        this.name = name.trim();
    }

    /**
     * Возвращает вес персоны в килограммах.
     *
     * @return вес персоны
     */
    public long getWeight() {
        return weight;
    }

    /**
     * Устанавливает вес персоны.
     *
     * @param weight новый вес в кг (должен быть > 0)
     * @throws IllegalArgumentException если вес <= 0
     */
    public void setWeight(long weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Вес персоны должен быть больше 0");
        }
        this.weight = weight;
    }

    /**
     * Возвращает гражданство персоны.
     *
     * @return гражданство персоны или null, если не указано
     */
    public Country getNationality() {
        return nationality;
    }

    /**
     * Устанавливает гражданство персоны.
     *
     * @param nationality новое гражданство (может быть null)
     */
    public void setNationality(Country nationality) {
        this.nationality = nationality;
    }

    /**
     * Сравнивает текущий объект Person с другим объектом на равенство.
     *
     * @param o объект для сравнения
     * @return true, если объекты равны; иначе false
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return weight == person.weight &&
                Objects.equals(name, person.name) &&
                nationality == person.nationality;
    }

    /**
     * Возвращает хеш-код объекта на основе его полей.
     *
     * @return хеш-код объекта
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, weight, nationality);
    }

    /**
     * Возвращает строковое представление объекта Person.
     *
     * @return строка в формате "Person{name='...', weight=..., nationality=...}"
     */
    @Override
    public String toString() {
        return "Person{" +
                "name='" + name + '\'' +
                ", weight=" + weight +
                ", nationality=" + nationality +
                '}';
    }
}

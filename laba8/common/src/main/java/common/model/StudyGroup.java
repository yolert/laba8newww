package common.model;

import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Класс для представления учебной группы.
 * Является основным хранимым объектом в коллекции программы.
 * Реализует интерфейс {@link Comparable} для сортировки по умолчанию (по полю {@code id}).
 *
 * <p>Поля класса:</p>
 * <ul>
 *   <li>{@code id} — уникальный идентификатор группы (автоматически генерируется, > 0)</li>
 *   <li>{@code name} — название группы (не может быть null или пустой строкой)</li>
 *   <li>{@code coordinates} — координаты местоположения группы (не может быть null)</li>
 *   <li>{@code creationDate} — дата создания группы (автоматически генерируется)</li>
 *   <li>{@code studentsCount} — количество студентов в группе (> 0)</li>
 *   <li>{@code shouldBeExpelled} — количество студентов, которых нужно отчислить (> 0)</li>
 *   <li>{@code formOfEducation} — форма обучения (может быть null)</li>
 *   <li>{@code semesterEnum} — семестр обучения (не может быть null)</li>
 *   <li>{@code groupAdmin} — администратор группы (может быть null)</li>
 * </ul>
 *
 * @see Comparable
 * @see Coordinates
 * @see Person
 * @see FormOfEducation
 * @see Semester
 */
public class StudyGroup implements Comparable<StudyGroup> {
    /**
     * Уникальный идентификатор учебной группы.
     * Поле не может быть null.
     * Значение поля должно быть больше 0 (кроме случая временного объекта с id=-1).
     * Значение этого поля должно быть уникальным.
     * Значение этого поля генерируется автоматически при добавлении в коллекцию.
     */
    private Long id;

    /**
     * Название учебной группы.
     * Поле не может быть null.
     * Строка не может быть пустой.
     */
    private String name;

    /**
     * Координаты местоположения учебной группы.
     * Поле не может быть null.
     *
     * @see Coordinates
     */
    private Coordinates coordinates;

    /**
     * Дата и время создания учебной группы.
     * Поле может быть null при создании временного объекта на клиенте.
     * На сервере оно всегда заполняется.
     *
     * @see ZonedDateTime
     */
    private ZonedDateTime creationDate;

    /**
     * Количество студентов в учебной группе.
     * Значение поля должно быть больше 0.
     */
    private int studentsCount;

    /**
     * Количество студентов, которых следует отчислить из группы.
     * Значение поля должно быть больше 0.
     */
    private long shouldBeExpelled;

    /**
     * Форма обучения группы.
     * Поле может быть null.
     *
     * @see FormOfEducation
     */
    private FormOfEducation formOfEducation;

    /**
     * Семестр обучения группы.
     * Поле не может быть null.
     *
     * @see Semester
     */
    private Semester semesterEnum;

    /**
     * Администратор учебной группы.
     * Поле может быть null.
     *
     * @see Person
     */
    private Person groupAdmin;

    /**
     * Конструктор класса StudyGroup.
     * Создаёт новый объект учебной группы с полной валидацией всех полей.
     * Допускает id = -1 и creationDate = null для временных объектов, создаваемых клиентом.
     *
     * @param id уникальный идентификатор группы (> 0, или -1 для временного объекта)
     * @param name название группы (не может быть null или пустой строкой)
     * @param coordinates координаты местоположения (не может быть null)
     * @param creationDate дата создания (может быть null для временного объекта)
     * @param studentsCount количество студентов (> 0)
     * @param shouldBeExpelled количество студентов к отчислению (> 0)
     * @param formOfEducation форма обучения (может быть null)
     * @param semesterEnum семестр обучения (не может быть null)
     * @param groupAdmin администратор группы (может быть null)
     * @throws IllegalArgumentException если нарушены ограничения полей
     */
    public StudyGroup(Long id, String name, Coordinates coordinates,
                      ZonedDateTime creationDate, int studentsCount,
                      long shouldBeExpelled, FormOfEducation formOfEducation,
                      Semester semesterEnum, Person groupAdmin) {
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        if (id != -1 && id <= 0) {
            throw new IllegalArgumentException("ID должен быть больше 0");
        }
        this.id = id;

        if (name == null) {
            throw new IllegalArgumentException("Название группы не может быть null");
        }
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название группы не может быть пустой строкой");
        }
        this.name = name.trim();

        if (coordinates == null) {
            throw new IllegalArgumentException("Координаты не могут быть null");
        }
        this.coordinates = coordinates;

        this.creationDate = creationDate;

        if (studentsCount <= 0) {
            throw new IllegalArgumentException("Количество студентов должно быть больше 0");
        }
        this.studentsCount = studentsCount;

        if (shouldBeExpelled <= 0) {
            throw new IllegalArgumentException("Количество студентов к отчислению должно быть больше 0");
        }
        this.shouldBeExpelled = shouldBeExpelled;

        this.formOfEducation = formOfEducation;

        if (semesterEnum == null) {
            throw new IllegalArgumentException("Семестр не может быть null");
        }
        this.semesterEnum = semesterEnum;

        this.groupAdmin = groupAdmin;
    }

    /**
     * Возвращает уникальный идентификатор учебной группы.
     *
     * @return идентификатор группы
     */
    public Long getId() {
        return id;
    }

    /**
     * Устанавливает уникальный идентификатор учебной группы.
     * Используется только для внутренних операций (например, при обновлении).
     *
     * @param id новый идентификатор (> 0)
     * @throws IllegalArgumentException если id <= 0 или равен null
     */
    public void setId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        if (id <= 0) {
            throw new IllegalArgumentException("ID должен быть больше 0");
        }
        this.id = id;
    }

    /**
     * Возвращает название учебной группы.
     *
     * @return название группы
     */
    public String getName() {
        return name;
    }

    /**
     * Устанавливает название учебной группы.
     *
     * @param name новое название (не может быть null или пустой строкой)
     * @throws IllegalArgumentException если имя некорректно
     */
    public void setName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Название группы не может быть null");
        }
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название группы не может быть пустой строкой");
        }
        this.name = name.trim();
    }

    /**
     * Возвращает координаты местоположения группы.
     *
     * @return координаты
     */
    public Coordinates getCoordinates() {
        return coordinates;
    }

    /**
     * Устанавливает координаты местоположения группы.
     *
     * @param coordinates новые координаты (не могут быть null)
     * @throws IllegalArgumentException если координаты равны null
     */
    public void setCoordinates(Coordinates coordinates) {
        if (coordinates == null) {
            throw new IllegalArgumentException("Координаты не могут быть null");
        }
        this.coordinates = coordinates;
    }

    /**
     * Возвращает дату создания группы.
     *
     * @return дата создания
     */
    public ZonedDateTime getCreationDate() {
        return creationDate;
    }

    /**
     * Устанавливает дату создания группы.
     * Обычно используется только для внутренних операций.
     *
     * @param creationDate новая дата создания (не может быть null)
     * @throws IllegalArgumentException если дата равна null
     */
    public void setCreationDate(ZonedDateTime creationDate) {
        if (creationDate == null) {
            throw new IllegalArgumentException("Дата создания не может быть null");
        }
        this.creationDate = creationDate;
    }

    /**
     * Возвращает количество студентов в группе.
     *
     * @return количество студентов
     */
    public int getStudentsCount() {
        return studentsCount;
    }

    /**
     * Устанавливает количество студентов в группе.
     *
     * @param studentsCount новое количество (> 0)
     * @throws IllegalArgumentException если количество <= 0
     */
    public void setStudentsCount(int studentsCount) {
        if (studentsCount <= 0) {
            throw new IllegalArgumentException("Количество студентов должно быть больше 0");
        }
        this.studentsCount = studentsCount;
    }

    /**
     * Возвращает количество студентов, которых следует отчислить.
     *
     * @return количество к отчислению
     */
    public long getShouldBeExpelled() {
        return shouldBeExpelled;
    }

    /**
     * Устанавливает количество студентов к отчислению.
     *
     * @param shouldBeExpelled новое количество (> 0)
     * @throws IllegalArgumentException если количество <= 0
     */
    public void setShouldBeExpelled(long shouldBeExpelled) {
        if (shouldBeExpelled <= 0) {
            throw new IllegalArgumentException("Количество студентов к отчислению должно быть больше 0");
        }
        this.shouldBeExpelled = shouldBeExpelled;
    }

    /**
     * Возвращает форму обучения группы.
     *
     * @return форма обучения или null
     */
    public FormOfEducation getFormOfEducation() {
        return formOfEducation;
    }

    /**
     * Устанавливает форму обучения группы.
     * Поле может быть установлено в null.
     *
     * @param formOfEducation новая форма обучения (может быть null)
     */
    public void setFormOfEducation(FormOfEducation formOfEducation) {
        this.formOfEducation = formOfEducation;
    }

    /**
     * Возвращает семестр обучения группы.
     *
     * @return семестр
     */
    public Semester getSemesterEnum() {
        return semesterEnum;
    }

    /**
     * Устанавливает семестр обучения группы.
     *
     * @param semesterEnum новый семестр (не может быть null)
     * @throws IllegalArgumentException если семестр равен null
     */
    public void setSemesterEnum(Semester semesterEnum) {
        if (semesterEnum == null) {
            throw new IllegalArgumentException("Семестр не может быть null");
        }
        this.semesterEnum = semesterEnum;
    }

    /**
     * Возвращает администратора группы.
     *
     * @return администратор или null
     */
    public Person getGroupAdmin() {
        return groupAdmin;
    }

    /**
     * Устанавливает администратора группы.
     * Поле может быть установлено в null.
     *
     * @param groupAdmin новый администратор (может быть null)
     */
    public void setGroupAdmin(Person groupAdmin) {
        this.groupAdmin = groupAdmin;
    }

    /**
     * Сравнивает текущую учебную группу с другой по идентификатору (id).
     * Реализует сортировку по умолчанию для класса.
     *
     * @param other другая учебная группа для сравнения
     * @return отрицательное число, если this < other;
     *         0, если this == other;
     *         положительное число, если this > other
     * @throws NullPointerException если other равен null
     */
    @Override
    public int compareTo(StudyGroup other) {
        if (other == null) {
            throw new NullPointerException("Нельзя сравнивать с null");
        }
        return this.id.compareTo(other.id);
    }

    /**
     * Сравнивает текущий объект StudyGroup с другим объектом на равенство.
     * Два объекта равны, если равны их идентификаторы (id).
     *
     * @param o объект для сравнения
     * @return true, если объекты равны; иначе false
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StudyGroup that = (StudyGroup) o;
        return Objects.equals(id, that.id);
    }

    /**
     * Возвращает хеш-код объекта на основе его идентификатора (id).
     *
     * @return хеш-код объекта
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Возвращает строковое представление объекта StudyGroup.
     * Используется для вывода информации о группе в консоль.
     *
     * @return строка в формате "StudyGroup{id=..., name='...', ...}"
     */
    @Override
    public String toString() {
        return "StudyGroup{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", coordinates=" + coordinates +
                ", creationDate=" + creationDate +
                ", studentsCount=" + studentsCount +
                ", shouldBeExpelled=" + shouldBeExpelled +
                ", formOfEducation=" + formOfEducation +
                ", semesterEnum=" + semesterEnum +
                ", groupAdmin=" + groupAdmin +
                '}';
    }
}
